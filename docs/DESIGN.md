# System Design, Interfaces & Spec Decisions

本文件合併原本的 `ARCHITECTURE.md`、`MODULE_INTERFACES.md` 與 `SPEC_DECISIONS.md`，作為開發時的單一設計規格參考。

> 只有 `domain/` 底下的五個檔案是 Domain Model；其餘套件皆為程式實作層，不列入分析階段的 Class Diagram。

---

## 1. 套件架構與責任邊界

路徑前綴：`src/main/java/edu/campus/maintenance/`

| Package／資料夾 | 責任 | 邊界 |
| --- | --- | --- |
| `app` | 啟動與可執行程式入口（`Main.java`） | 不在 `Main` 寫業務邏輯 |
| `domain` | 五個核心類別（`User`、`Student`、`Administrator`、`Equipment`、`MaintenanceRequest`）與既定 API | 不新增 Domain Controller／Form／Notification／Enum |
| `application` | `SessionContext`、`RequestFlow`、`SubmissionOutcome`（UI 到 Domain 的 adapter 與結果封裝） | 實作層介面；不取代 UML 原方法或新增 Domain Class |
| `infrastructure` | 單一記憶體儲存（`MemoryStore`） | 所有查詢必須共用，無獨立 PendingList |
| `demo` | 唯一 D0 測試資料（`DemoData`） | 不在各畫面重新建帳號／設備／案件集合 |
| `business` | 實作層規則／查詢 helper（如 `DuplicateQueries`；`DetailsRules` 目前位於 `support`） | 僅供 Domain 方法委派，不新增 Domain Class |
| `support` | 字串常數（`IssueCategories`、`RepairStatuses`）、`DetailsRules` 與 `FeatureNotImplementedException` | 不新增核心領域類別或改變既有資料型別 |
| `ui`、`ui/screen`、`ui/dialog`、`ui/state` | Swing 畫面、視覺樣式（`CampusStyle`／`RequestStepAppearance`／`PhotoPreviewLabel`）、對話框與 `RequestDraft` 草稿 | 不持有正式案件的新增狀態，不預先建案 |
| `src/test` | 無第三方依賴的契約與骨架測試 | 完成業務後以真正需求測試替換對應 TODO guard |
| `scripts` | 跨平台 build／test／run 腳本 | 路徑相對於專案，`JAVA_HOME` 可由個人環境提供 |

### UI 與資料保存機制

- `RootPanel` 持有同一個 `SessionContext`、`RequestDraft`、`RequestFlow`。
- `RequestWizardPanel` 以 `CardLayout` 切換四步驟，跨畫面資料保存於 UI `RequestDraft`；Detail 欄位在 Back／Next／Preview 時同步回同一草稿。
- 登入物件提供姓名、學號、預設電話；當次聯絡方式修改不回寫帳號。
- 步驟導覽與預覽切換不呼叫正式建案，也不代表驗證通過；`Receipt` 未取得真實保存案件時維持顯示 `NOT SUBMITTED`。

---

## 2. Module Interface Table

既定 Domain APIs 依 UML DOCX；`application`／`infrastructure`／`ui` APIs 為本骨架的共同開發提案，需小組確認。以下介面皆可編譯，標記 TODO 者尚未實作，不可當成可用業務服務。

| Module | Responsible Files | Input | Output | Method Signature | Dependencies | Integration Point |
| --- | --- | --- | --- | --- | --- | --- |
| Login and Role Identification | `application/SessionContext.java`、`domain/User.java` | username、password | `Optional<User>`；登入物件實際 subtype | `SessionContext.login(String,String): Optional<User>`；`User.login(String,String): Boolean`；`SessionContext.logout(): void` | `MemoryStore.users` | LoginPanel → RootPanel → Student／Administrator Dashboard；已接 Demo |
| Equipment Query | `domain/Equipment.java` | `location:String` | 同地點 `List<Equipment>` | `Equipment.queryEquipment(String): List<Equipment>` static；四個 `getter():String` | `MemoryStore.equipment` | EquipmentStepPanel；已接；改地點清除設備 |
| Student Auto-fill | `domain/User.java`、`Student.java` | 登入 Student | 姓名、學號、預設電話 | `getName():String`、`getPhone():String`、`getStudentId():String` | `SessionContext` | `DetailsStepPanel.bind(Student)`；聯絡不回寫 User |
| Draft Storage | `ui/state/RequestDraft.java` | 當次欄位與 Student | 同一份 UI 草稿，無正式 ID／狀態 | `begin(Student):void`、`setEquipment(Equipment):void`、`setDetails(String,String,String,String):void`、`clear():void` | UI session | RootPanel 共用實例；Back／Preview 保留；修改重設 consent |
| Required Fields Validation | `domain/MaintenanceRequest.java`、`support/DetailsRules.java`、`application/RequestFlow.java` | 候選資料 | `Boolean` | `validateRequiredFields():Boolean`（委派 `DetailsRules.validateRequiredFields` 並核對 `MemoryStore` 固定設備清單）；adapter `validateDetails(Student,RequestDraft):Boolean` | valid Equipment、固定分類 | Details → Next；最終確認也須重驗 |
| Photo Validation | `domain/MaintenanceRequest.java`、`support/DetailsRules.java` | `photoPath:String`（空可選） | `Boolean` | `validatePhoto(String):Boolean` static（委派 `DetailsRules.validatePhoto`）；adapter 同名 | 檔案可讀、JPEG／PNG 解碼 | DetailsStepPanel Choose Photo 與最終重驗 |
| Duplicate Request Detection | `domain/MaintenanceRequest.java`、`business/DuplicateQueries.java` | `Equipment` | `Boolean` | `checkDuplicateRequest(Equipment):Boolean` static（委派 `DuplicateQueries.hasOpenRequest`）；adapter `checkDuplicate(Equipment):Boolean` | `MemoryStore.requests`、OPEN statuses | Next 與最終提交；已實作（同 `equipmentId` 且四種未結案命中，排除 `COMPLETED`／`REJECTED`） |
| Authorized Issue Summary | `domain/MaintenanceRequest.java`、`business/DuplicateQueries.java`、`RequestFlow.java` | Equipment＋授權決策 | `List<Map<String,Object>>`；未核准阻擋 | `getOpenRequestSummaries(Equipment):List<Map<String,Object>>` static（委派 `DuplicateQueries.getOpenRequestSummaries`）；adapter `approvedSummaries(Equipment)` | 與 duplicate 同篩選條件 | BR06 待小組核准；目前維持 TODO／預設阻擋，UI 採 Boolean 降級提醒 |
| Review and Confirmation | `ui/screen/ReviewStepPanel.java`、`RequestFlow.java`、`application/SubmissionOutcome.java`、`ui/RootPanel.java` | Student、RequestDraft | 預覽或 `SubmissionOutcome` | `bind(Student,RequestDraft):void`；`confirm(Student,RequestDraft):MaintenanceRequest`；`submit(Student,RequestDraft):SubmissionOutcome` | draft、domain submit | 只能 Confirm 呼叫 `submitRequest`；預覽不得建案；未確認重複按 `Submit Anyway` 刷新 Review 再次確認（SC15／BR07） |
| Cancel Request | `domain/Student.java`、`RequestFlow.java`、`RootPanel.java` | 取消確認及 draft | 清除或保留 | `Student.cancelDraft():void`；adapter `cancel(Student,RequestDraft):void` | CancelConfirmationDialog | 繼續編輯維持原步驟；確認取消由 `RequestFlow` 清除 UI 草稿，`RootPanel` 清除預覽並返回學生首頁；案件與通知維持原樣 |
| Request Creation | `Student.java`、`MaintenanceRequest.java`、`MemoryStore.java` | Equipment、category、description、contactInfo、photoPath、allowDuplicate | 已保存 `MaintenanceRequest`（驗證失敗回 `null`） | `Student.submitRequest(Equipment,String,String,String,String,Boolean):MaintenanceRequest`；`createRequest():MaintenanceRequest`；`MemoryStore.saveNew(MaintenanceRequest):void` | 全部驗證、正式儲存契約（G03） | S-3／S-4；已實作並接通完整驗證、防重複提交與失敗零副作用 |
| Unique ID and Initial Status | `domain/MaintenanceRequest.java`、`MemoryStore.java` | 正式建案時機 | `String` ID／`void` | `generateRequestId():String`；`initializeStatus():void` | 共用 `MemoryStore` 既有 ID 集合、`LocalDateTime` | 只在正式建案，不在 candidate constructor；已實作 |
| Administrator Notification | `MaintenanceRequest.java`、`Administrator.java`、`SubmissionOutcome.java` | 已保存 request | `void`、實際 notifies 關聯與 `Map<String,Boolean>` 結果 | `notifyAdministrator():void`；`receiveNotification(MaintenanceRequest):void` | 全部 Administrator，先 save 再通知 | S-4；各一次、不寄 Email；實際接收結果由 `SubmissionOutcome.notificationResults()` 傳遞給回執（G06） |
| Notification List | `domain/Administrator.java`、`ui/screen/NotificationListPanel.java` | 已登入 Administrator | 該人 `List<MaintenanceRequest>` | `getNotifications():List<MaintenanceRequest>` | 個人 notifies 集合 | `NotificationListPanel.bind`；D0 為 0，新案建案後自動呈現且 Refresh 不重複 |
| Submission Receipt | `ui/screen/ReceiptStepPanel.java`、`ui/RootPanel.java` | 已保存 request 與通知結果（或 null） | 真實資訊或 `NOT SUBMITTED` | `bind(MaintenanceRequest):void`；`bind(MaintenanceRequest,Map<String,Boolean>):void`（G06） | 真正保存與通知結果 | 已實作並於 `RootPanel` 接通；含空值防呆與個別管理員接收明細 |
| Pending Request Query | `domain/Administrator.java` | 目前正式集合 | `PENDING_REVIEW` 的 `List<MaintenanceRequest>` | `viewPendingRequests():List<MaintenanceRequest>` | `MemoryStore.requests` | `PendingRequestListPanel`；已接最小 UC03，無獨立 pending list |

### 實作層共同契約（P00／G01–G06）

以下為依《五人分工與職責說明書 v1.0》定案的實作層契約提案（不新增 Domain Class、不修改既有 UML 簽章）：

| 契約 ID | Owner | 契約定義與責任邊界 |
| --- | --- | --- |
| **G01** | B／D | `DetailsRules.validateRequiredFields(Equipment, String, String)` 與 `validatePhoto(String)`（現位於 `support/DetailsRules.java`）；`MaintenanceRequest` 同名方法委派之並核對 `MemoryStore` 固定設備清單。 |
| **G02** | C／D | `business/DuplicateQueries.hasOpenRequest(Equipment): Boolean` 已實作並由 `MaintenanceRequest` 委派；`getOpenRequestSummaries(Equipment): List<Map<String, Object>>` 依 BR06 授權待確認維持 TODO。 |
| **G03** | D | `MemoryStore.saveNew(MaintenanceRequest): void`（`synchronized`）已實作；驗證正式 ID／時間／`PENDING_REVIEW` 狀態、防重複 ID 與重複物件，僅負責保存、不發通知；並提供 `containsRequest` 與 `allocateRequestId`。 |
| **G04** | C／D | 已定案並完成：`Student.cancelDraft(): void` 不持有 Swing 元件，由 `RequestFlow.cancel` 呼叫 `student.cancelDraft()` 與 `draft.clear()`，`RootPanel` 清除畫面預覽並返回首頁。 |
| **G05** | D／B／C | 已實作 `application/SubmissionOutcome.java` 與 `RequestFlow.submit(Student, RequestDraft): SubmissionOutcome`，在不改 Domain 簽章也不重複提交的前提下區分 `CREATED`、`MISSING_REQUIRED_FIELDS`、`INVALID_PHOTO`、`UNCONFIRMED_DUPLICATE`、`REJECTED`。 |
| **G06** | D／E | 已實作並接通：保留 `ReceiptStepPanel.bind(MaintenanceRequest)` 並提供 overload `bind(MaintenanceRequest, Map<String, Boolean>)`，由 `RootPanel` 傳入 `SubmissionOutcome.notificationResults()` 顯示個別管理員實際接收結果。 |

### 開發順序與整合邊界

```mermaid
flowchart LR
    C[Confirm shared contracts] --> D[Five Domain Classes and shared MemoryStore]
    D --> A[Login and Equipment]
    D --> B[Details and Photo Validation]
    D --> Q[Duplicate and Authorized Summary]
    B --> F[Final Revalidation and Request Creation]
    Q --> F
    F --> S[Save then Notify Every Administrator]
    A --> I[Wire RootPanel and RequestFlow]
    S --> I
    I --> R[Real Receipt and Pending Query]
    R --> T[Run SC01-SC20 and AC01-AC12]
```

- `MemoryStore.saveNew`、通知結果傳遞（G06）與取消協作（G04）皆已定案並實作於實作層，維持五個 Domain Classes 不變；所有正式查詢均讀同一 `MemoryStore.shared()`。
- 核准摘要前，Boolean duplicate 可繼續開發；summary UI 不得成為主流程阻塞點。任何未完成 API 均須明確失敗，不得回傳假成功。

---

## 3. 規格基準、衝突決策與不可改動契約

### 採用來源

1. `UC01_擴充版_UML系統規格書.docx`：§5 BR01–11、§6–7 Domain Model、附錄 A S-1–4／E1–5、附錄 C AC01–12／待確認事項。
2. `系統功能與Demo展示規格書.docx`：13 畫面、20 個 Scenario、第五章 D0 測試資料。
3. `期末專題說明 2026.pptx`：課程與繳交背景，不擴大系統功能。

### 規格衝突與實作決策

| 衝突／不確定處 | 採用依據與處理 |
| --- | --- |
| 舊 `class_diagram_uc01_v3.png` 使用 `IssueCategory`／`RepairStatus`、無 `allowDuplicate` | 本輪 DOCX 明定 `String`，`Student.submitRequest` 使用 `category:String` 與 `allowDuplicate:Boolean`；舊圖不覆蓋新規格，圖由組員另行同步 |
| `IssueCategory`／`RepairStatus` 型別 | 實際型別為 `String`；使用 `IssueCategories`／`RepairStatuses` 常數工具，不新增 Enum 或 Domain Class |
| UML 型別對應 | `Boolean` 保留 wrapper；`void` 用 `void`；日期時間用 `java.time.LocalDateTime` |
| Domain 方法未實作 | 拋 `FeatureNotImplementedException`；驗證失敗回 `null` 只適用未來完成的 `submitRequest` |
| Constructor／fixture factory／補充 getter | 標為 implementation supplement；fixture 匯入不是 UC01 建案，不得在提交按鈕呼叫 |
| `student`、`equipment` 關聯 | Java 以 reference fields 實現 UML association；不在 `MaintenanceRequest` 另外存 `location` |
| 候選物件 | ID／`requestDate`／`repairStatus` 皆為 `null`，不入正式集合；不新增 `DRAFT`／`CANCELLED`／`VALIDATING` |
| 匿名摘要授權（BR06） | 原檔 C.1 待核准；`approvedSummaries` 預設阻擋，UI 只保留有／無未結案。不得傳他人完整物件、總數或分組 |
| 五個 Domain Classes 限制 | `domain` 僅五個類別；`SessionContext`、`RequestFlow`、`MemoryStore`、`RequestDraft`、UI 類別皆屬實作層 |
| 存取與通知失敗政策 | 原規格未定義回滾／補送／重試；留待確認，回執不得硬寫全部成功 |
| 永久資料、圖庫、正式帳號安全 | 本次僅離線記憶體 Demo，不新增此類功能；停止程式即重設資料 |

### 不可改動的行為契約

- 主流程順序：**最終確認重新驗證 → 唯一 ID／建案時間／`PENDING_REVIEW` → 儲存 → 所有管理員站內通知 → 實際回執**。
- 修改／驗證失敗／取消不得留下任何案件或通知。
- 待審核清單只做狀態篩選，沒有 `addToPendingList`；通知、審核、派工與 Technician 範圍不可混淆。
- 新增或變更 public 介面時，必須在 PR 記錄「來源、提案或已確認、相依模組、同步文件」，禁止默默更改既定契約。

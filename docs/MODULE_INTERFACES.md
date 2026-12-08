# Module Interface Table

路徑前綴 `src/main/java/edu/campus/maintenance/`。既定 Domain APIs 依 UML DOCX；application／infrastructure／UI APIs 是本骨架的共同開發提案，需小組確認。這些介面可先編譯；TODO 不能當成可用業務服務。

| Module | Responsible Files | Input | Output | Method Signature | Dependencies | Integration Point |
| --- | --- | --- | --- | --- | --- | --- |
| Login and Role Identification | application/SessionContext.java、domain/User.java | username、password | Optional<User>；登入物件實際 subtype | `SessionContext.login(String,String): Optional<User>`；`User.login(String,String): Boolean`；`SessionContext.logout(): void` | MemoryStore.users | LoginPanel → RootPanel → Student／Administrator Dashboard；已接 Demo |
| Equipment Query | domain/Equipment.java | location:String | 同地點 List<Equipment> | `Equipment.queryEquipment(String): List<Equipment>` static；四個 getter():String | MemoryStore.equipment | EquipmentStepPanel；已接；改地點清除設備 |
| Student Auto-fill | domain/User.java、Student.java | 登入 Student | 姓名、學號、預設電話 | `getName():String`、`getPhone():String`、`getStudentId():String` | SessionContext | DetailsStepPanel.bind(Student)；聯絡不回寫 User |
| Draft Storage | ui/state/RequestDraft.java | 當次欄位與 Student | 同一份 UI 草稿，無正式 ID／狀態 | `begin(Student):void`、`setEquipment(Equipment):void`、`setDetails(String,String,String,String):void`、`clear():void` | UI session | RootPanel 共用實例；Back／Preview 保留；修改重設 consent |
| Required Fields Validation | domain/MaintenanceRequest.java、application/RequestFlow.java | 候選資料 | Boolean；目前拋 TODO | `validateRequiredFields():Boolean`；adapter `validateDetails(Student,RequestDraft):Boolean` | valid Equipment、固定分類 | Details → Next；最終確認也須重驗；TODO |
| Photo Validation | domain/MaintenanceRequest.java | photoPath:String（空可選） | Boolean；目前拋 TODO | `validatePhoto(String):Boolean` static；adapter 同名 | 檔案可讀、JPEG／PNG 解碼 | DetailsStepPanel Choose Photo；驗證後才預覽；TODO |
| Duplicate Request Detection | domain/MaintenanceRequest.java | Equipment | Boolean；目前拋 TODO | `checkDuplicateRequest(Equipment):Boolean` static；adapter `checkDuplicate(Equipment):Boolean` | MemoryStore.requests、OPEN statuses | Next 與最終提交；TODO；不是檢查描述是否相同 |
| Authorized Issue Summary | domain/MaintenanceRequest.java、RequestFlow.java | Equipment＋授權決策 | List<Map<String,Object>>；未核准阻擋 | `getOpenRequestSummaries(Equipment):List<Map<String,Object>>` static；adapter `approvedSummaries(Equipment)` 同回傳型別 | 與 duplicate 同篩選條件 | BR06 待核准；keys 僅 issueCategory:String／repairStatus:String／count:Integer；目前不傳 UI |
| Review and Confirmation | ui/screen/ReviewStepPanel.java、RequestFlow.java | Student、RequestDraft | 預覽或正式提交結果 | `bind(Student,RequestDraft):void`；`confirm(Student,RequestDraft):MaintenanceRequest` | draft、domain submit | 只能 Confirm 呼叫 submitRequest；預覽不得建案；final integration TODO |
| Cancel Request | domain/Student.java、RequestFlow.java | 取消確認及 draft | 清除或保留 | `Student.cancelDraft():void`；adapter `cancel(Student,RequestDraft):void` | CancelConfirmationDialog | 未實作時拋 TODO 並保留；完成後清 UI 暫存且無案件／通知 |
| Request Creation | Student.java、MaintenanceRequest.java | Equipment、category、description、contactInfo、photoPath、allowDuplicate | 已保存 MaintenanceRequest；未來驗證失敗 null | `Student.submitRequest(Equipment,String,String,String,String,Boolean):MaintenanceRequest`；`createRequest():MaintenanceRequest` | 全部驗證、正式儲存契約 | S-3／S-4；目前 TODO；MemoryStore 正式 save API 尚待確認 |
| Unique ID and Initial Status | domain/MaintenanceRequest.java | 正式建案時機 | String ID／void | `generateRequestId():String`；`initializeStatus():void` | 既有 ID 集合、LocalDateTime | 只在正式建案，不在 candidate constructor；TODO |
| Administrator Notification | MaintenanceRequest.java、Administrator.java | 已保存 request | void、實際 notifies 關聯 | `notifyAdministrator():void`；`receiveNotification(MaintenanceRequest):void` | 全部 Administrator，先 save | S-4；各一次、不寄 Email；TODO；通知結果回執資料形式待確認 |
| Notification List | domain/Administrator.java | 已登入 Administrator | 該人 List<MaintenanceRequest> | `getNotifications():List<MaintenanceRequest>` | 個人 notifies 集合 | NotificationListPanel.bind；讀取已接，D0 0 筆 |
| Submission Receipt | ui/screen/ReceiptStepPanel.java | 已保存 request 或 null | 真實資訊或 NOT SUBMITTED | `bind(MaintenanceRequest):void`；domain `getRequestId():String`、`getRequestDate():LocalDateTime`、`getRepairStatus():String` | 真正保存與通知結果 | 版面已備；成功路徑目前刻意關閉，待完成保存核對／通知結果綁定 |
| Pending Request Query | domain/Administrator.java | 目前正式集合 | PENDING_REVIEW 的 List<MaintenanceRequest> | `viewPendingRequests():List<MaintenanceRequest>` | MemoryStore.requests | PendingRequestListPanel；已接最小 UC03，沒有獨立 pending list |

## 開發順序與整合邊界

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

`MemoryStore` 正式保存 API、通知結果資料與 draft disposal callback 尚未定義於原 UML，必須先提出具體共同契約。不要讓每位組員新增自己的集合／候選 DTO／Enum；所有正式查詢必須讀同一儲存來源。

核准摘要前，Boolean duplicate 可繼續開發；summary UI 不得成為主流程阻塞點。任何未完成 API 均明確失敗，不能用 TODO return true／false／null／emptyList 假裝成功。

# 實作進度 Checklist 與五人分工（UC01）

所有項目以實際程式與測試為準。核心開發與整合任務（P00–P11）已完成並通過 9 組自動化測試（520 assertions）；**下方最終人工驗收 Checklist（SC01–SC20 實測紀錄與乾淨 JDK 21 解壓驗證）可依團隊展示與報告進度逐項勾選存證**。沒有新增 UC04–06 的完整功能、Email、獨立 PendingList 或持久草稿狀態。

> 本文件依《五人分工與職責說明書 v1.0（2026-12-09）》同步，以 **A–E／P00–P11** 取代舊版 I01–I12 分工，不再重複維護兩套工作清單。

## 已接好的骨架

- [x] JDK 21 編譯、啟動入口與無外部依賴的 build/test/run。
- [x] 五個 Domain Classes 的屬性、繼承、關聯與方法簽章（`issueCategory`、`repairStatus` 維持 `String`）。
- [x] 單一 D0：2 Student、2 Administrator、6 Equipment、7 既有案件、6 狀態。
- [x] 最小 Demo 登入／分流、登出、設備查詢與詳情。
- [x] UI 暫存、身分帶入、當次聯絡修改不回寫帳號、四步驟 CardLayout 版面。
- [x] 管理員待審核動態查詢（D0 2 筆）與實際通知集合讀取（D0 0 筆）。
- [x] TODO 明確失敗；成功回執未接好前保持 `NOT SUBMITTED`。

## 共同介面與待確認決策（G01–G06）

保留既定 Domain APIs；G01–G06 實作層契約均已完成對齊並串接，僅 **BR06 匿名分組摘要授權** 維持待核准降級模式：

- [x] **G01（B／D）**：採用 `support/DetailsRules.java` 提供 `validateRequiredFields(Equipment, String, String)` 與 `validatePhoto(String)`，由 `MaintenanceRequest` 委派並核對 `MemoryStore` 固定設備清單。
- [x] **G02（C／D）**：`business/DuplicateQueries.hasOpenRequest(Equipment): Boolean` 已實作並由 `MaintenanceRequest` 委派；`getOpenRequestSummaries(Equipment)` 依 BR06 授權決策維持明確 TODO。
- [x] **G03（D）**：`MemoryStore.saveNew(MaintenanceRequest): void`（`synchronized`）已實作唯一 ID 檢查、正式保存一次、失敗不留副作用，且不負責發通知。
- [x] **G04（C／D）**：`Student.cancelDraft(): void` 保留 UML 介面不持有 Swing 元件，`RequestFlow.cancel(Student, RequestDraft)` 清除當次 UI `RequestDraft`，`RootPanel` 同步清除預覽並返回學生首頁。
- [x] **G05（D／B／C）**：已實作 `application/SubmissionOutcome.java` 與 `RequestFlow.submit(Student, RequestDraft)`，在不改 Domain 簽章下明確區分失敗原因。
- [x] **G06（D／E）**：保留 `ReceiptStepPanel.bind(MaintenanceRequest)` 並已實作 overload `bind(MaintenanceRequest, Map<String, Boolean>)`，由 `RootPanel` 傳入實際管理員接收結果顯示明細。
- [ ] **BR06 摘要授權（原檔 C.1）**：待小組確認；未核准前維持 Boolean 降級提醒，不顯示總數、分組或他人原始資料。

---

## 五人分工與職責總覽（A–E）

| 成員 | 負責模組 | 必做功能 | 主要檔案 | 依賴 | 交付成果 | Review |
| --- | --- | --- | --- | --- | --- | --- |
| **A** | Login／Dashboards／Step 1 | 角色分流、設備詳情、D0；建置驗證 | `User`、`Equipment`、`DemoData`；入口畫面 | 既有 API；D 路由 | 可進入 Step 2；一致資料與可重現建置 | D |
| **B** | Step 2: Provide Issue Details | 本人資料、表單、必填、照片驗證／預覽 | `DetailsStepPanel`、`DetailsRules*` | A 資料；C 草稿；D 委派 | 可保留、可驗證的輸入與合法預覽 | C；D 核對介面 |
| **C** | Step 3: Review and Confirm | 查重、授權摘要、預覽、修改、取消 | `ReviewStepPanel`、`RequestDraft`、`DuplicateQueries*` | B 規則；D 取消串接 | 明確確認或返回／取消（不提前建案） | B；D 核對串接 |
| **D** | Request Creation & Notification | 最終重驗、ID、保存、狀態、全員通知、整合 | `MaintenanceRequest`、`Student`、`Administrator`、`MemoryStore`、`RequestFlow`、`RootPanel` | B／C 規則；A 基線 | 真正建案、通知與回執資料 | A；B／C 核對規則 |
| **E** | Step 4 & Pending Requests | 回執顯示；既有待審核查詢、列表與刷新 | `ReceiptStepPanel`、`PendingRequestListPanel` | D 真實資料；D0 可先測 | 兩個可驗收的簡單畫面（不承擔核心整合） | A 或 D |

> `*` 表示尚未建立或待確認位置的實作層 helper 提案，不是新增 Domain Class。`Main`／Dashboard／`PendingRequestListPanel` 等已存在，優先沿用骨架，不重寫整套後端。

---

## GitHub Issues 規劃（P00–P11）

> `P00–P11` 為規劃代號（非實際 GitHub Issue 編號）。括號／星號 `*` 為新增檔案提案；`J = src/main/java/edu/campus/maintenance/`、`T = src/test/java/edu/campus/maintenance/test/`。

| Issue | Owner／Reviewer | Branch／依賴 | 主要檔案 | 驗收條件與對應需求 |
| --- | --- | --- | --- | --- |
| [x] **P00** Confirm Shared Interfaces and File Ownership | **D**；R: A（主要），B／C 核對規則，E 核對顯示 | `chore/shared-contracts`（已合併 PR #6） | `docs/DESIGN.md`、`docs/TODO.md`、`DuplicateQueries`、`SubmissionOutcome`、`T/AllTests.java` | 已完成 G01–G06 契約定案、文件同步與測試入口統一註冊 |
| [x] **P01** Complete Login, Dashboards and Equipment Selection | **A**；R: D | `feat/login-equipment`（已合併 PR #5） | `J/domain/{User,Equipment}.java`、`J/application/SessionContext.java`、`J/ui/screen/{LoginPanel,StudentDashboardPanel,AdministratorDashboardPanel,EquipmentStepPanel}.java`、`T/AuthEquipmentTest.java` | 已完成登入去空白／Enter 支援、角色分流、地點設備防呆與 `AuthEquipmentTest` |
| [x] **P02** Verify Demo Data and Build Instructions | **A**；R: D | `test/demo-data-bootstrap`（已合併 PR #7；乾淨 JDK 21 驗證待 P11） | `J/demo/DemoData.java`、`scripts/*`、`README.md`、`T/DemoDataTest.java` | 已完成 D0 基線測試與 `build.ps1`/`build.sh` 清除舊編譯檔；最終乾淨解壓驗證留待 P11 |
| [x] **P03** Implement Required Fields and Photo Validation | **B**；R: C（主要），D 核對介面 | `yuting`（已合併 PR #1）＋ D 委派（PR #6） | `J/support/DetailsRules.java`、`J/support/IssueCategories.java`、`J/ui/dialog/{RequiredFieldsDialog,InvalidPhotoDialog}.java` | 已完成必填與 JPEG/PNG 真實解碼驗證，並由 `MaintenanceRequest` 委派與核對固定設備清單 |
| [x] **P04** Complete Issue Details Form and Photo Preview | **B**；R: C（主要），D 核對介面 | `yuting`（PR #1）＋ `ru-AC08`（PR #2）＋ `ru-UI`（PR #8） | `J/ui/screen/{DetailsStepPanel,PhotoPreviewLabel}.java`、`J/ui/UiSupport.java` | 已完成唯讀帶入、電話可改不回寫、驗證後縮圖預覽與錯誤保留輸入 |
| [x] **P05** Implement Duplicate Detection and Authorized Summary | **C**；R: B（主要），D 核對介面 | `feat/duplicate-check`（已合併 PR #9；BR06 摘要待核准） | `J/business/DuplicateQueries.java`、`J/support/RepairStatuses.java`、`J/ui/dialog/DuplicateRequestDialog.java`、`T/DuplicateQueriesTest.java` | 已完成 Boolean 查重與 6 狀態測試；BR06 匿名分組摘要維持未核准降級模式 |
| [x] **P06** Complete Review, Modify and Cancel Flow | **C**；R: B（主要），D 核對串接 | `ru-AC08`（PR #2）＋ `ru-AC09`（PR #4）＋ `ru-UI`（PR #8） | `J/ui/screen/ReviewStepPanel.java`、`J/ui/dialog/{DuplicateRequestDialog,CancelConfirmationDialog}.java`、`J/ui/state/RequestDraft.java` | 已完成完整預覽與縮圖同步、返回重設同意與 Step 1–3 取消兩分支清除預覽 |
| [x] **P07** Implement Final Validation and Request Creation | **D**；R: A（主要），B／C 核對規則 | `chore/shared-contracts`（PR #6） | `J/domain/{Student,MaintenanceRequest}.java`、`J/infrastructure/MemoryStore.java`、`J/application/{RequestFlow,SubmissionOutcome}.java`、`J/ui/RootPanel.java`、`T/SubmissionIntegrationTest.java` | 已完成最終重驗、唯一 ID／時間／`PENDING_REVIEW`、正式保存（`7→8`）、防連點與 SC15 重複同意刷新 |
| [x] **P08** Implement Notifications and Administrator Notification Screen | **D**；R: A（主要），B／C 核對串接 | `chore/shared-contracts`（PR #6） | `J/domain/{MaintenanceRequest,Administrator}.java`、`J/application/RequestFlow.java`、`J/ui/screen/{NotificationListPanel,RequestTablePanel}.java`、`T/NotificationTest.java` | 已完成保存後全員通知（A001／A002 各 `0→1`）、去重、離線接收與實際結果回報 |
| [x] **P09** Bind Submission Receipt to Saved Request | **E**；R: A 或 D | `feat/submission-receipt`（已合併 PR #10） | `J/ui/screen/ReceiptStepPanel.java`、`T/ReceiptPendingViewTest.java` | 已完成真實回執顯示、空值防呆、個別管理員通知明細、G06 overload 與專屬測試 |
| [x] **P10** Verify Pending Request List and Refresh | **E**；R: A 或 D | `feat/pending-requests`（本分支）＋ `feat/submission-receipt`（PR #10 測試） | `J/ui/screen/PendingRequestListPanel.java`、`T/ReceiptPendingViewTest.java` | 已完成空列表提示與常數統一，並驗證 D0 2 筆、新案後 3 筆、反覆 Refresh 不重複累加 |
| [x] **P11** Integrate UC01 and Run Cross-role Regression | **D**；R: A（主要），B／C 核對各段，E 核對顯示 | 全流程整合完成（9 組自動化測試、520 assertions 通過） | `J/ui/{RootPanel,RequestWizardPanel}.java`、`T/AllTests.java`、`docs/*`、`README.md` | 已完成 UC01 端到端整合、視覺統一、TODO 清理、9 組測試回歸與文件同步 |

---

## 檔案 Ownership 與測試責任

`J = src/main/java/edu/campus/maintenance/`、`T = src/test/java/edu/campus/maintenance/test/`。

### 程式碼檔案 Ownership

- **Member A**：`J/domain/{User,Equipment}.java`、`J/application/SessionContext.java`、`J/demo/DemoData.java`、`J/app/Main.java`、`J/ui/MainFrame.java`、`J/ui/screen/{LoginPanel,StudentDashboardPanel,AdministratorDashboardPanel,EquipmentStepPanel}.java`、`scripts/*`。
- **Member B**：`J/ui/screen/DetailsStepPanel.java`、`J/ui/dialog/{RequiredFieldsDialog,InvalidPhotoDialog}.java`、`J/ui/UiSupport.java`、`J/support/IssueCategories.java`、`J/business/DetailsRules.java*`（目前 `main` 位於 `J/support/DetailsRules.java`）。
- **Member C**：`J/ui/screen/ReviewStepPanel.java`、`J/ui/dialog/{DuplicateRequestDialog,CancelConfirmationDialog}.java`、`J/ui/state/RequestDraft.java`、`J/support/RepairStatuses.java`、`J/business/DuplicateQueries.java*`。
- **Member D**：`J/domain/{Student,MaintenanceRequest,Administrator}.java`、`J/infrastructure/MemoryStore.java`、`J/application/RequestFlow.java`、`J/ui/{RootPanel,RequestWizardPanel,Screen}.java`、`J/ui/screen/{NotificationListPanel,RequestTablePanel}.java`、`J/support/FeatureNotImplementedException.java`。
- **Member E**：`J/ui/screen/{ReceiptStepPanel,PendingRequestListPanel}.java`（以兩個既有畫面顯示、按鈕與刷新為上限，不改 Domain／共用表格／RootPanel，不處理核心衝突）。

### 測試與文件協作

- **Member A**：維護 `T/ContractTest.java`；新增提案 `AuthEquipmentTest.java*`、`DemoDataTest.java*`；核對 `README.md`、安裝段與交付設定檔。
- **Member B／C**：各自提交正反測試（B：`DetailsRulesTest.java*`；C：`DuplicateQueriesTest.java*`、`DraftFlowTest.java*`）。
- **Member D**：維護 `T/{AllTests,Checks,SkeletonTest,UiSmokeTest}.java` 與新增提案 `SubmissionIntegrationTest.java*`、`NotificationTest.java*`；統一註冊測試並移轉 TODO guard；協調 `README.md`、`docs/DESIGN.md`、`docs/TODO.md`、`.github/pull_request_template.md` 同步。
- **Member E**：`ReceiptPendingViewTest.java*`（可選）與少量顯示操作證據即可，不承擔整合測試框架。

---

## 整合流程與檢查點（G1–G7）

順序：`P00（契約定案）` → 平行 `A（P01／P02）`、`B（P03／P04）`、`C（P05／P06）` → `D（P07 保存）` → `D（P08 通知）` → `E（P09／P10 顯示與刷新，可先以 D0／受控 fixture 平行測試）` → `D（P11 整合與回歸）`。

| Gate | 整合檢查點／退出條件 |
| --- | --- |
| **G1** | D0 與共同介面（G01–G06）、owner、提案及測試入口已確認 |
| **G2** | B／C 規則具備正反測試；不靠假成功供 UI 前進 |
| **G3** | 第一次真正成功建案：唯一 ID、時間、`PENDING_REVIEW`、只保存一筆 |
| **G4** | A001／A002 都收到該筆通知，且先保存後通知 |
| **G5** | 真實回執、通知、待審核列表為同一 ID；待審核 `2→3` |
| **G6** | E1–E5、最終照片失效／新重複／連點正確阻擋；失敗無新增或通知 |
| **G7** | A 乾淨解壓，JDK 21 編譯／啟動通過；交付實測紀錄 |

---

## BR／AC／Scenario 對應

| 待完成工作 | Rule／AC | 驗證方式與完成條件 |
| --- | --- | --- |
| 必填驗證與缺漏提示 | BR02／AC03 | SC02、SC12；有效 Equipment、固定分類、trim 描述；失敗零案件／通知 |
| 照片格式／讀取／解碼／預覽 | BR04／AC04、AC05 | SC03、SC14、SC16；jpg/jpeg/png 大小寫、空附件、偽裝、損毀、最終失效 |
| 重複查詢 | BR05／AC06 | SC04、SC05、SC11、SC20；同 `equipmentId` 且 `PENDING_REVIEW`／`APPROVED`／`PENDING`／`IN_PROGRESS`；排除 `COMPLETED`／`REJECTED` |
| 授權匿名摘要 | BR06／AC07 | SC19、SC20；三欄 Map、count Integer、總數加總；不得送他人完整案件給學生 UI；未核准只有 Boolean |
| 返回／修改／重複確認 | BR07／AC08 | SC04–06、SC15；返回保留資料、重設同意，仍送出後也要預覽與最終確認 |
| 完整取消流程 | BR11／AC09 | SC07、SC08；確認放棄清草稿與預覽；取消放棄回原步驟，不產生案件／通知 |
| 最終重驗與建案 | BR07、BR08／AC10、AC12 | SC01、SC02、SC15–17；必填／照片／新重複重驗，唯一 ID、`LocalDateTime`、`PENDING_REVIEW`；一次有效提交一筆 |
| 儲存後所有管理員通知 | BR10／AC11、AC12 | SC09、SC17；A001／A002 各一次；不寄 Email，不新增 Notification Domain Class |
| 真正回執串接 | BR08／AC10 | SC01、SC05；`RootPanel` 保存實際 request 及通知結果後才導向 Receipt，與正式紀錄一致 |
| 新案自動出現在待審核查詢 | BR09／AC11 | SC10；完成提交後 `2→3`；無獨立 pending list、無 `addToPendingList` |
| 跨角色／完整回歸 | 全部 BR、AC、S-1–4、E1–5 | SC01–SC20；表格紀錄實際結果、版本與證據；不以骨架 smoke test 充當完成品驗收 |

## 最終驗收 Checklist（全部待實測）

> 骨架可啟動、UI Preview 或測試 fixture 均不算成功建案；每項勾選須附版本、執行者與證據。

- [ ] 登入／登出與角色限制正確（SC18）；地點切換、固定設備與詳情正確（AC02）。
- [ ] 姓名／學號唯讀；聯絡可修改／清空且不回寫 `User`（AC01）。
- [ ] 缺設備、分類、全空白描述阻擋且保留（AC03）；合法或無照片可過（AC04）。
- [ ] 錯副檔名、偽裝、損毀、不可讀與最終失效照片被阻擋（AC05）。
- [ ] 同設備四種未結案命中，兩種已結案排除；摘要僅依授權顯示（AC06／07）。
- [ ] Back／修改保留並重設同意；Submit Anyway 後仍須預覽與確認（AC08）。
- [ ] 取消兩分支正確，確認放棄清草稿且無案件／通知（AC09）。
- [ ] 最終重驗、唯一 ID、建立時間、`PENDING_REVIEW`；回執與保存結果一致（AC10）。
- [ ] 先保存後通知全部管理員，各一次；待審核依狀態出現新案（AC11）。
- [ ] 最終新重複／照片失效／連點正確處理，失敗零副作用（AC12）。
- [ ] D0 成功一次：案件 `7→8`、待審核 `2→3`、A001／A002 通知各 `0→1`，四處 ID 相同。
- [ ] SC01–SC20 實際結果完整；BR01–11、AC01–12、S-1–4、E1–5 有證據或阻擋說明。
- [ ] 乾淨解壓以 JDK 21 編譯／啟動；未增加範圍外功能；完成品不以開發預覽冒充成功。

## 不可用來趕工的替代方式

- 不把 TODO 方法改成固定 `true`／`false`、`null`、空清單或假成功。
- 不在預覽就呼叫 `createRequest`，不先分配正式 ID／狀態。
- 不跳過最終照片／必填／重複檢查，不把 Submit Anyway 當成正式提交。
- 不將 `COMPLETED`／`REJECTED` 當成未結案，不混淆 `PENDING` 與 `PENDING_REVIEW`。
- 不新增 `DRAFT`、`CANCELLED`、`VALIDATING`、`urgencyLevel` 或獨立 PendingList。
- 不為展示額外實作完整審核、派工、Technician 工作台。

## 測試演進與最新基線

- `SkeletonTest` 現僅保留尚未核准之 **BR06 匿名分組摘要**（`DuplicateQueries.getOpenRequestSummaries`、`MaintenanceRequest.getOpenRequestSummaries` 與 `RequestFlow.approvedSummaries`）的明確阻擋測試；其餘核心方法均已由正向、反向與副作用測試取代。
- 最新自動化測試已於 Windows（`--release 21`）通過 9 組測試套件（`ContractTest`、`DemoDataTest`、`AuthEquipmentTest`、`SkeletonTest`、`DuplicateQueriesTest`、`SubmissionIntegrationTest`、`NotificationTest`、`ReceiptPendingViewTest`、`UiSmokeTest`）：`ALL_TESTS_PASSED assertions=520`、`BOOT_OK users=4 equipment=6 requests=7`（macOS／Linux 原生環境與乾淨解壓 JDK 21 驗證待 P11 補齊）。
- 正式 D-N 提交後之預期差額（案件 `7→8`、待審核 `2→3`、A001／A002 通知各 `0→1`、四處 ID 一致）已於自動化測試驗證通過。

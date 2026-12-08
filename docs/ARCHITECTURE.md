# Project Architecture and File Ownership

以下為本 ZIP 完整 Directory Tree。`build/` 是執行後才產生的輸出，不包含於交付包。只有 `domain/` 的五個檔案是 Domain Model；其餘都是程式實作層。

```text
campus-maintenance-system/
├── .github/
│   └── pull_request_template.md
├── docs/
│   ├── AI_USAGE.md
│   ├── ARCHITECTURE.md
│   ├── GITHUB_WORKFLOW.md
│   ├── ISSUES.md
│   ├── MODULE_INTERFACES.md
│   ├── SPEC_DECISIONS.md
│   ├── TEST_RESULTS.md
│   └── TODO.md
├── scripts/
│   ├── build.ps1
│   ├── build.sh
│   ├── run.ps1
│   ├── run.sh
│   ├── test.ps1
│   └── test.sh
├── src/
│   ├── main/
│   │   └── java/
│   │       └── edu/
│   │           └── campus/
│   │               └── maintenance/
│   │                   ├── app/
│   │                   │   └── Main.java
│   │                   ├── application/
│   │                   │   ├── RequestFlow.java
│   │                   │   └── SessionContext.java
│   │                   ├── demo/
│   │                   │   └── DemoData.java
│   │                   ├── domain/
│   │                   │   ├── Administrator.java
│   │                   │   ├── Equipment.java
│   │                   │   ├── MaintenanceRequest.java
│   │                   │   ├── Student.java
│   │                   │   └── User.java
│   │                   ├── infrastructure/
│   │                   │   └── MemoryStore.java
│   │                   ├── support/
│   │                   │   ├── FeatureNotImplementedException.java
│   │                   │   ├── IssueCategories.java
│   │                   │   └── RepairStatuses.java
│   │                   └── ui/
│   │                       ├── dialog/
│   │                       │   ├── CancelConfirmationDialog.java
│   │                       │   ├── DuplicateRequestDialog.java
│   │                       │   ├── InvalidPhotoDialog.java
│   │                       │   └── RequiredFieldsDialog.java
│   │                       ├── screen/
│   │                       │   ├── AdministratorDashboardPanel.java
│   │                       │   ├── DetailsStepPanel.java
│   │                       │   ├── EquipmentStepPanel.java
│   │                       │   ├── LoginPanel.java
│   │                       │   ├── NotificationListPanel.java
│   │                       │   ├── PendingRequestListPanel.java
│   │                       │   ├── ReceiptStepPanel.java
│   │                       │   ├── RequestTablePanel.java
│   │                       │   ├── ReviewStepPanel.java
│   │                       │   └── StudentDashboardPanel.java
│   │                       ├── state/
│   │                       │   └── RequestDraft.java
│   │                       ├── MainFrame.java
│   │                       ├── RequestWizardPanel.java
│   │                       ├── RootPanel.java
│   │                       ├── Screen.java
│   │                       └── UiSupport.java
│   └── test/
│       └── java/
│           └── edu/
│               └── campus/
│                   └── maintenance/
│                       └── test/
│                           ├── AllTests.java
│                           ├── Checks.java
│                           ├── ContractTest.java
│                           ├── SkeletonTest.java
│                           └── UiSmokeTest.java
├── .editorconfig
├── .gitattributes
├── .gitignore
└── README.md
```

## 資料夾責任

| Package／資料夾 | 責任 | 邊界 |
| --- | --- | --- |
| app | 啟動與可執行程式入口 | 不在 Main 寫業務邏輯 |
| domain | 五個核心類別與既定 API | 不新增 Domain Controller／Form／Notification／Enum |
| application | Session、UI 到 Domain 的 adapter | 新介面是共同契約提案；不取代 UML 原方法 |
| infrastructure | 單一記憶體儲存 | 所有查詢必須共用，無獨立 PendingList |
| demo | 唯一 D0 測試資料 | 不在各畫面重新建帳號／設備／案件集合 |
| support | 字串常數與明確 TODO 例外 | 不新增核心功能或改變資料型別 |
| ui、ui/screen、ui/dialog、ui/state | Swing、畫面／對話框及 UI 草稿 | 不持有正式案件的新增狀態，不預先建案 |
| src/test | 無第三方依賴的契約及骨架測試 | 完成業務後以真正需求測試替換對應 TODO guard |
| scripts | 跨平台 build／test／run | 路徑相對於專案，JAVA_HOME 可由個人環境提供 |
| docs、.github | 契約、開發與 GitHub 協作說明 | 非新增 UML 分析成果或已發佈 Issues |

## 每個檔案用途

| File Path | 用途與負責模組 |
| --- | --- |
| `.editorconfig` | UTF-8、縮排與檔案結尾一致性。 |
| `.gitattributes` | 跨平台文字換行規則。 |
| `.github/pull_request_template.md` | PR 範本；需求 ID、介面、測試、風險與 review。 |
| `.gitignore` | 排除 build／IDE／環境檔／截圖／壓縮檔。 |
| `README.md` | 安裝、啟動、Demo 帳號、狀態、協作與後續工作總覽。 |
| `docs/AI_USAGE.md` | AI 協助程式及畫面之紀錄草稿，提醒如實記錄貢獻與分析來源。 |
| `docs/ARCHITECTURE.md` | 完整 Directory Tree、逐檔責任、UI 狀態與 ownership。 |
| `docs/GITHUB_WORKFLOW.md` | 從解壓縮、Git 初始化、首次 Push 到 feature branch／PR 的逐步指令。 |
| `docs/ISSUES.md` | 尚未發佈的 Issues、branch、owner 與驗收標準。 |
| `docs/MODULE_INTERFACES.md` | Module Interface Table、資料輸入／輸出、方法、依賴及串接點。 |
| `docs/SPEC_DECISIONS.md` | 來源優先序、String／舊 Enum 差異、實作補充與待確認事項。 |
| `docs/TEST_RESULTS.md` | 本次實際環境、編譯／測試結果與未驗證限制。 |
| `docs/TODO.md` | 待實作功能、BR／AC／Scenario 對照與測試演進。 |
| `scripts/build.ps1` | Windows 編譯 main／test，打包 runnable JAR，固定 Java 21 目標。 |
| `scripts/build.sh` | macOS／Linux Bash 編譯與 JAR 打包。 |
| `scripts/run.ps1` | Windows 啟動主程式，必要時先 build，可傳遞 app arguments。 |
| `scripts/run.sh` | Bash 啟動主程式，支援 JAVA_HOME 與參數。 |
| `scripts/test.ps1` | Windows 重新編譯、192 項骨架檢查及 --check 啟動。 |
| `scripts/test.sh` | Bash 骨架測試及 --check；在 Windows Git Bash 自動使用分號 classpath。 |
| `src/main/java/edu/campus/maintenance/app/Main.java` | Application Entry Point；D0 啟動、GUI／--check／--smoke-ui 模式。 |
| `src/main/java/edu/campus/maintenance/application/RequestFlow.java` | application adapter；將 UI 呼叫導向既定 Domain API，摘要預設禁止。 |
| `src/main/java/edu/campus/maintenance/application/SessionContext.java` | 最小 Demo 登入與目前 User／角色生命週期；登出清 session。 |
| `src/main/java/edu/campus/maintenance/demo/DemoData.java` | 依 Demo 規格第五章載入 D0；帳號、設備、七筆案件及真實關聯。 |
| `src/main/java/edu/campus/maintenance/domain/Administrator.java` | User 子類別；notifies 關聯、通知接收 TODO、個人通知讀取與動態待審核查詢。 |
| `src/main/java/edu/campus/maintenance/domain/Equipment.java` | 固定設備四屬性、依地點查詢及顯示 getter。 |
| `src/main/java/edu/campus/maintenance/domain/MaintenanceRequest.java` | 候選及既有案件資料；所有正式業務 API 保留，未完成明確失敗。 |
| `src/main/java/edu/campus/maintenance/domain/Student.java` | User 子類別；學號、submitRequest／cancelDraft TODO，保留完整簽章。 |
| `src/main/java/edu/campus/maintenance/domain/User.java` | Abstract User；原規格五個屬性、Demo 憑證驗證、姓名與電話 getter。 |
| `src/main/java/edu/campus/maintenance/infrastructure/MemoryStore.java` | 唯一記憶體資料來源；唯讀集合快照與 Demo 種子載入；正式 save API 待確認。 |
| `src/main/java/edu/campus/maintenance/support/FeatureNotImplementedException.java` | 明確的尚未實作例外；禁止回傳假成功。 |
| `src/main/java/edu/campus/maintenance/support/IssueCategories.java` | 六個 issueCategory String 常數；不是 Enum 或新 Domain Class。 |
| `src/main/java/edu/campus/maintenance/support/RepairStatuses.java` | 六個 repairStatus String 常數與四種未結案集合；不是 Enum。 |
| `src/main/java/edu/campus/maintenance/ui/MainFrame.java` | Swing 主視窗與 RootPanel 容器。 |
| `src/main/java/edu/campus/maintenance/ui/RequestWizardPanel.java` | 四步驟 CardLayout 與明確標記的 UI Preview 按鈕。 |
| `src/main/java/edu/campus/maintenance/ui/RootPanel.java` | 角色限制、根 CardLayout、畫面串接與待完成提交／取消的單一協調點。 |
| `src/main/java/edu/campus/maintenance/ui/Screen.java` | UI 畫面識別 Enum；與 issueCategory／repairStatus 無關。 |
| `src/main/java/edu/campus/maintenance/ui/UiSupport.java` | 基本版面、按鈕、訊息與空值顯示工具。 |
| `src/main/java/edu/campus/maintenance/ui/dialog/CancelConfirmationDialog.java` | Continue Editing／Confirm Cancellation 決定視窗。 |
| `src/main/java/edu/campus/maintenance/ui/dialog/DuplicateRequestDialog.java` | 有／無重複提醒、返回或仍送出；未授權不顯示摘要。 |
| `src/main/java/edu/campus/maintenance/ui/dialog/InvalidPhotoDialog.java` | 非法照片的替換／移除提示文字。 |
| `src/main/java/edu/campus/maintenance/ui/dialog/RequiredFieldsDialog.java` | 必填缺漏提示視窗骨架；欄位級診斷待完成。 |
| `src/main/java/edu/campus/maintenance/ui/screen/AdministratorDashboardPanel.java` | 管理員通知、待審核入口與登出。 |
| `src/main/java/edu/campus/maintenance/ui/screen/DetailsStepPanel.java` | Step 2：身分唯讀、分類／描述／聯絡／選填附件與預覽位置。 |
| `src/main/java/edu/campus/maintenance/ui/screen/EquipmentStepPanel.java` | Step 1：依地點重新列設備，設備詳情與 UI 草稿綁定。 |
| `src/main/java/edu/campus/maintenance/ui/screen/LoginPanel.java` | Username／Password 欄位與登入 callback。 |
| `src/main/java/edu/campus/maintenance/ui/screen/NotificationListPanel.java` | 只顯示目前管理員實際收到的通知關聯。 |
| `src/main/java/edu/campus/maintenance/ui/screen/PendingRequestListPanel.java` | 只顯示目前 PENDING_REVIEW 動態查詢結果。 |
| `src/main/java/edu/campus/maintenance/ui/screen/ReceiptStepPanel.java` | Step 4：未提交顯示 NOT SUBMITTED；保存資訊及通知結果串接待完成。 |
| `src/main/java/edu/campus/maintenance/ui/screen/RequestTablePanel.java` | 唯讀案件 JTable 共用 UI 元件，沒有審核或派工按鈕。 |
| `src/main/java/edu/campus/maintenance/ui/screen/ReviewStepPanel.java` | Step 3：僅讀目前草稿；修改與最終確認 callback，不建立案件。 |
| `src/main/java/edu/campus/maintenance/ui/screen/StudentDashboardPanel.java` | 學生身分、開啟申請與登出入口。 |
| `src/main/java/edu/campus/maintenance/ui/state/RequestDraft.java` | UI 暫存；不含案件編號／時間／狀態，修改重設重複同意。 |
| `src/test/java/edu/campus/maintenance/test/AllTests.java` | 標準函式庫測試入口；任一失敗會以非零碼結束。 |
| `src/test/java/edu/campus/maintenance/test/Checks.java` | 測試斷言與預期例外檢查工具。 |
| `src/test/java/edu/campus/maintenance/test/ContractTest.java` | Reflection 核對原規格屬性、繼承、private／public、static、參數／回傳型別。 |
| `src/test/java/edu/campus/maintenance/test/SkeletonTest.java` | D0／查詢／登入／暫存與禁止假成功的整合檢查。 |
| `src/test/java/edu/campus/maintenance/test/UiSmokeTest.java` | EDT 建立 Swing 元件、實際按鈕、CardLayout 與角色存取限制的無視窗測試。 |

## UI 與資料保存

RootPanel 持有同一個 SessionContext、RequestDraft、RequestFlow；RequestWizardPanel 以 CardLayout 切換四步驟，跨畫面資料保存於 UI RequestDraft。Detail 欄位在 Back／Next／Preview 時同步回同一草稿。登入物件提供姓名、學號、預設電話；當次聯絡修改不改帳號。

UI Preview 只測版面與導航，不呼叫正式建案，不表示任何驗證已通過。Receipt 未取得真實保存案件時顯示 NOT SUBMITTED。目前確認提交會顯示 TODO；成功回執路徑刻意保持關閉，等待保存及通知結果契約。

## 初步 File Ownership

| Member | 單一主要 Owner 範圍 | 合作限制 |
| --- | --- | --- |
| Member A | User、Equipment、Administrator；Login／Equipment／Administrator 的畫面 | Administrator.receiveNotification 與 B 的 notify 呼叫先對齊 |
| Member B | MaintenanceRequest、Student.submitRequest 與核心規則 | MaintenanceRequest 僅一人同時修改；其他人可做 UI、測試或提 review |
| Member C | RequestDraft、Details、Review、Receipt、對話框 UI | Student.cancelDraft 修改先與 B 約定交接，不能同時改 Student.java |
| Member D | Main、MemoryStore、SessionContext、RequestFlow、RootPanel、RequestWizardPanel；最終整合 | 其他模組透過 callback／adapter 接入，避免同時改 RootPanel |
| Member E | Installation 說明補充、兩張指定截圖 | 不改 src、資料種子、核心規則、整合；延遲不阻塞主要開發 |

這是便於骨架接續開發的 ownership 起點，不是已確認的完整人力工時分配。詳細 Issues 見 ISSUES.md。程式五個 Domain Classes 不因協作分工而拆成新增領域類別。

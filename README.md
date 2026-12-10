# Campus Maintenance System

校園維修申請與進度管理系統的 Java Swing 桌面應用程式，Repository Name：`Campus-Maintenance`。

以 `UC01 Submit Maintenance Request` 為核心，並支援 `UC07` Demo 登入與 `UC03` 管理員待審核案件查詢。五個核心 Domain Classes、共用記憶體儲存與 D0 測試資料均已串接完成，提供完整的四步驟報修精靈、驗證、查重提醒、正式建案、全員管理員站內通知與申請回執。

## Project Introduction and System Features

| 模組 | 目前實作狀態 |
| --- | --- |
| Demo Login and Role Identification | 已完成：最小 Demo 帳密驗證（支援去空白與 Enter 登入）及 Student／Administrator 分流與權限防護 |
| Equipment Query | 已完成：固定三教室（A101／A102／B201）篩選、六項設備詳情顯示、切換地點清除舊選擇與未選阻擋 |
| Student Information Auto-fill | 已完成：姓名／學號唯讀自動帶入，當次聯絡方式預設為帳號電話且可改／清空，不回寫帳號 |
| Four-step Wizard | 已完成：統一視覺風格的 CardLayout 四步驟流程，Back／Edit 保留草稿並重設重複同意 |
| Request Details Form & Required Validation | 已完成：`DetailsRules`＋固定設備清單驗證（有效設備、固定六分類、非空白描述）；失敗阻擋並保留輸入 |
| Photo Validation and Preview | 已完成：選填 `.jpg`／`.jpeg`／`.png`（不分大小寫）可讀與真實解碼驗證，Step 2／Step 3 同步等比縮圖預覽 |
| Duplicate Request Detection | 已完成：依同 `equipmentId` 與四種未結案狀態（`PENDING_REVIEW`／`APPROVED`／`PENDING`／`IN_PROGRESS`）偵測，排除已結案 |
| Authorized Issue Summary (BR06) | 依規格採未核准降級模式：`DuplicateQueries.getOpenRequestSummaries` 維持明確 TODO、`RequestFlow.approvedSummaries` 預設阻擋，僅顯示有／無未結案提醒 |
| Review and Confirmation | 已完成：完整草稿與照片預覽、最終重驗（必填／照片／未確認重複）、防連點提交與失敗零副作用 |
| Cancel Request | 已完成：Step 1–3 取消確認視窗；繼續編輯留原步驟保留資料，確認取消清空草稿與畫面預覽並回首頁，零案件／零通知 |
| Request Creation / Unique ID / Initial Status | 已完成：正式建案產生唯一編號、記錄 `LocalDateTime`、初始化為 `PENDING_REVIEW` 並寫入共用 `MemoryStore` |
| Administrator Notifications | 已完成：正式保存後向全部管理員（A001／A002，不論是否登入）各送一次站內通知並防重複 |
| Submission Receipt | 已完成：顯示已保存案件編號、時間、設備、地點、狀態及各管理員實際通知結果；未建案維持 `NOT SUBMITTED` |
| Pending Request List | 已完成：依 `PENDING_REVIEW` 動態查詢；D0 顯示 2 筆，成功建立新案後動態更新為 3 筆，支援 `Refresh` |

沒有完整審核、派工、維修人員工作台或 UC02 個人案件查詢。沒有 Email、外部 API、雲端服務或資料庫；關閉程式即重設記憶體資料。

## Technology Stack

- JDK 21（編譯固定 `--release 21`）。
- Java Swing、CardLayout、Java 標準函式庫。
- `ArrayList` 及唯讀集合快照，共用 `MemoryStore`；結束程式即失去執行中資料。
- 原規格 `issueCategory`、`repairStatus` 維持 **String**，固定值放在 constants utility；沒有 `IssueCategory`／`RepairStatus` Enum。
- 不使用 Maven／Gradle，避免外部依賴下載；腳本直接執行 `javac`、`jar`、`java`。

## Project Structure

```text
Campus-Maintenance/
├── .github/pull_request_template.md
├── .editorconfig
├── .gitattributes
├── .gitignore
├── README.md
├── docs/
│   ├── DESIGN.md
│   ├── TODO.md
│   └── AI_USAGE.md
├── scripts/
│   ├── build.ps1
│   ├── test.ps1
│   ├── run.ps1
│   ├── build.sh
│   ├── test.sh
│   └── run.sh
├── src/main/java/edu/campus/maintenance/
│   ├── app/Main.java
│   ├── application/{SessionContext,RequestFlow,SubmissionOutcome}.java
│   ├── business/DuplicateQueries.java
│   ├── domain/{User,Student,Administrator,Equipment,MaintenanceRequest}.java
│   ├── infrastructure/MemoryStore.java
│   ├── demo/DemoData.java
│   ├── support/{DetailsRules,FeatureNotImplementedException,IssueCategories,RepairStatuses}.java
│   └── ui/
│       ├── {CampusStyle,MainFrame,RootPanel,RequestWizardPanel,Screen,UiSupport}.java
│       ├── state/RequestDraft.java
│       ├── dialog/{RequiredFieldsDialog,InvalidPhotoDialog,DuplicateRequestDialog,CancelConfirmationDialog}.java
│       └── screen/{LoginPanel,StudentDashboardPanel,EquipmentStepPanel,DetailsStepPanel,
│           PhotoPreviewLabel,RequestStepAppearance,ReviewStepPanel,ReceiptStepPanel,
│           AdministratorDashboardPanel,RequestTablePanel,NotificationListPanel,PendingRequestListPanel}.java
└── src/test/java/edu/campus/maintenance/test/
    └── {AllTests,AuthEquipmentTest,Checks,ContractTest,DemoDataTest,DuplicateQueriesTest,
        NotificationTest,ReceiptPendingViewTest,SkeletonTest,SubmissionIntegrationTest,UiSmokeTest}.java
```

大括號是精簡列示；完整套件責任與介面規格見 [DESIGN](docs/DESIGN.md)。編譯產生的 `build/` 不納入 Git／交付 ZIP。

## Prerequisites and Installation

安裝 JDK 21（需有 `java`、`javac`、`jar`）及 Git。任一 JDK 21 發行版皆可；不需 IDE 或額外函式庫。Clone 或解壓縮本專案後，進入含 `README.md` 的專案根目錄（例如 `Campus-Maintenance`）。

### Windows PowerShell

```powershell
cd Campus-Maintenance
java -version
javac -version
git --version
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/build.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/test.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/run.ps1
```

`-ExecutionPolicy Bypass` 僅套用本次腳本處理程序，不修改永久設定。若學校政策不允許執行腳本，使用下方純 JDK 指令。若電腦有多個 JDK，先將 `JAVA_HOME` 指向自己的 JDK 21 安裝資料夾；腳本會優先使用它，否則使用 PATH。請勿把個人的設定路徑寫入 Repository。

### macOS / Linux

```bash
cd Campus-Maintenance
java -version
javac -version
git --version
# macOS 裝了多個版本時可使用：export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
bash scripts/build.sh
bash scripts/test.sh
bash scripts/run.sh
```

JDK／Git 安裝方式依各人作業系統與發行版處理，安裝完成後以上版本指令須成功。腳本使用 `bash` 呼叫，不需要先修改 executable bit。

### 不使用腳本的基本編譯與執行

Windows PowerShell：

```powershell
New-Item -ItemType Directory -Force build/classes | Out-Null
$sources = Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --release 21 -encoding UTF-8 -d build/classes $sources
java -cp build/classes edu.campus.maintenance.app.Main
```

macOS / Linux：

```bash
mkdir -p build/classes
find src/main/java -name '*.java' > build/main-sources.txt
javac --release 21 -encoding UTF-8 -d build/classes @build/main-sources.txt
java -cp build/classes edu.campus.maintenance.app.Main
```

## How to Run and Inspect Screens

```text
java -jar build/campus-maintenance-system.jar
java -jar build/campus-maintenance-system.jar --check
java -jar build/campus-maintenance-system.jar --smoke-ui
```

- `--check` 不開視窗，應顯示 `BOOT_OK users=4 equipment=6 requests=7`。
- `--smoke-ui` 在有桌面的環境啟動視窗、切換 9 個畫面並自動關閉；可加第二個參數指定預覽 PNG 輸出位置。無 GUI 時回傳非零結束碼。
- **Student 流程**：登入後點 `Submit Maintenance Request` → Step 1 選擇地點與設備 → Step 2 填寫問題分類、描述與選填照片（自動驗證格式與解碼並顯示縮圖）→ 點 `Validate and Next` 執行必填、照片與重複案件檢查 → Step 3 核對完整內容與照片預覽 → 點 `Confirm Submission` 執行最終重驗、正式建案與通知全體管理員 → Step 4 顯示真實案件編號、時間、設備、地點、狀態及個別管理員通知結果。
- 若在 Step 3 遇到尚未確認的重複案件並點選 `Submit Anyway`，系統會記錄同意並刷新 Step 3 畫面，待學生再次點選 `Confirm Submission` 後正式建案（BR07／SC15）。
- 建案前任一步驟點 `Cancel` 皆可選擇「繼續編輯（留原頁保留資料）」或「確認取消（清空草稿與預覽回首頁，零案件／零通知）」。
- **Administrator 流程**：登入後可查實際站內通知（D0 為 0 筆，新案建立後 A001／A002 各增為 1 筆）與待審核案件清單（D0 為 2 筆，新案建立後動態更新為 3 筆），並可透過 `Refresh` 重新載入。
- 切換角色須先 `Log Out`；學生不可進入管理員畫面，管理員不可進入學生報修草稿。

## Demo Accounts and D0 Data

下列憑證完全虛構，只供離線課堂 Demo，不使用真實帳密。

| Role | Username | Password | ID |
| --- | --- | --- | --- |
| Student | `student01` | `DemoS01!` | `S001` |
| Student | `student02` | `DemoS02!` | `S002` |
| Administrator | `admin01` | `DemoA01!` | `A001` |
| Administrator | `admin02` | `DemoA02!` | `A002` |

固定地點 A101、A102、B201，各兩項設備；七筆案件涵蓋六種既定狀態。`DemoData.reset()` 重建同一 D0 基線，不重複累加；UI 沒有新增設備或變更種子狀態的功能。所有模組都讀取同一 `MemoryStore.shared()`。

## Team Collaboration Rules

1. 介面規格與分工見 [System Design & Module Interfaces](docs/DESIGN.md) 與 [TODO / 五人分工清單](docs/TODO.md)；實作層 helper 與 DTO 皆不屬於 Domain Model。
2. 維持五個 Domain Classes（`User`、`Student`、`Administrator`、`Equipment`、`MaintenanceRequest`），不新增 Controller／Form／Notification 領域類別或 Enum。
3. 未核准的功能（如 BR06 匿名分組摘要）維持明確阻擋或降級行為，不得以假成功掩蓋。

### Branch & Commit Convention

- 分支命名：`chore/shared-contracts`、`feat/login-equipment`、`test/demo-data-bootstrap`、`feat/details-validation`、`feat/duplicate-check`、`feat/submission-receipt` 等。
- Commit 前綴：`feat:`、`fix:`、`test:`、`docs:`、`refactor:`、`chore:`。
- 流程：同步 `main` → 建立分支 → 執行 `scripts/test` → 開 PR 到 `main` → Review 通過後合併。

## Validation and Next Work

- 自動化測試目前包含 9 組測試套件（`ContractTest`、`DemoDataTest`、`AuthEquipmentTest`、`SkeletonTest`、`DuplicateQueriesTest`、`SubmissionIntegrationTest`、`NotificationTest`、`ReceiptPendingViewTest`、`UiSmokeTest`），已於 Windows 驗證通過（`ALL_TESTS_PASSED assertions=520`、`BOOT_OK users=4 equipment=6 requests=7`）。
- 完整五人分工進度、BR／AC／Scenario 對應與最終人工驗收清單（含 SC01–SC20 實測紀錄與乾淨 JDK 21 解壓驗證）見 [TODO](docs/TODO.md)。
- AI 使用聲明見 [AI_USAGE](docs/AI_USAGE.md)。

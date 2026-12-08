# Campus Maintenance System

校園維修申請與進度管理系統的 Java Swing **開發骨架**，Repository Name：`campus-maintenance-system`。

以 `UC01 Submit Maintenance Request` 為核心，提供五人協作所需的 Domain Model、畫面框架、共用 D0 測試資料與可編譯介面。目前尚未完成報修業務邏輯，不能作為期末完成品提交。

## Project Introduction and System Features

| 模組 | 本版 Development Status |
| --- | --- |
| Demo Login and Role Identification | 已接最小 Demo 驗證與 Student／Administrator 分流，非正式帳號系統 |
| Equipment Query | 已接固定三教室篩選與四項設備詳情 |
| Student Information Auto-fill | 姓名／學號唯讀，當次聯絡方式可改／清空，不回寫帳號 |
| Four-step Wizard | CardLayout、Back 與明確標為 UI Preview 的四畫面切換可用 |
| Request Details Form | 基本元件及 UI 暫存已接，完整驗證待實作 |
| Photo Validation and Preview | 選檔及預覽元件已備妥；驗證 TODO，未通過前不顯示合法預覽 |
| Required Fields / Duplicate / Summary | Domain API 保留；TODO 明確拋出例外，不回假 true／false／空摘要 |
| Review and Confirmation | 草稿可讀預覽；最終提交 TODO，不建案 |
| Cancel Request | 確認視窗及串接點已備妥；domain 取消 TODO，確認後會告知未完成並保留資料 |
| Request Creation / Unique ID / Initial Status / Notification | TODO；不可顯示建案成功或假通知 |
| Submission Receipt | 無已保存案件時顯示 `NOT SUBMITTED`，僅供版面預覽 |
| Administrator Notifications | 已接本管理員實際集合讀取；D0 為 0，接收通知邏輯 TODO |
| Pending Request List | 已接 `PENDING_REVIEW` 動態查詢；D0 正確顯示 2 筆 |

沒有完整審核、派工、維修人員工作台或 UC02 個人案件查詢。沒有 Email、外部 API、雲端服務、資料庫。

## Technology Stack

- JDK 21（編譯固定 `--release 21`）。
- Java Swing、CardLayout、Java 標準函式庫。
- ArrayList 及唯讀集合快照，共用 `MemoryStore`；結束程式即失去執行中資料。
- 原規格 `issueCategory`、`repairStatus` 維持 **String**，固定值放在 constants utility；沒有 `IssueCategory`／`RepairStatus` Enum。
- 不使用 Maven／Gradle，避免初始依賴下載；腳本直接執行 `javac`、`jar`、`java`。

## Project Structure

```text
campus-maintenance-system/
├── .github/pull_request_template.md
├── .editorconfig
├── .gitattributes
├── .gitignore
├── README.md
├── docs/
│   ├── ARCHITECTURE.md
│   ├── MODULE_INTERFACES.md
│   ├── SPEC_DECISIONS.md
│   ├── GITHUB_WORKFLOW.md
│   ├── ISSUES.md
│   ├── TODO.md
│   ├── TEST_RESULTS.md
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
│   ├── application/{SessionContext,RequestFlow}.java
│   ├── domain/{User,Student,Administrator,Equipment,MaintenanceRequest}.java
│   ├── infrastructure/MemoryStore.java
│   ├── demo/DemoData.java
│   ├── support/{FeatureNotImplementedException,IssueCategories,RepairStatuses}.java
│   └── ui/
│       ├── {MainFrame,RootPanel,RequestWizardPanel,Screen,UiSupport}.java
│       ├── state/RequestDraft.java
│       ├── dialog/{RequiredFieldsDialog,InvalidPhotoDialog,DuplicateRequestDialog,CancelConfirmationDialog}.java
│       └── screen/{LoginPanel,StudentDashboardPanel,EquipmentStepPanel,DetailsStepPanel,
│           ReviewStepPanel,ReceiptStepPanel,AdministratorDashboardPanel,RequestTablePanel,
│           NotificationListPanel,PendingRequestListPanel}.java
└── src/test/java/edu/campus/maintenance/test/
    └── {AllTests,Checks,ContractTest,SkeletonTest,UiSmokeTest}.java
```

大括號是精簡列示；完整逐檔目錄及責任見 [ARCHITECTURE](docs/ARCHITECTURE.md)。編譯產生的 `build/` 不納入 Git／交付 ZIP。

## Prerequisites and Installation

安裝 JDK 21（需有 `java`、`javac`、`jar`）及 Git。任一 JDK 21 發行版皆可；不需 IDE 或額外函式庫。先解壓縮本專案，再進入含 README 的資料夾。

### Windows PowerShell

```powershell
cd campus-maintenance-system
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
cd campus-maintenance-system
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

macOS：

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
- Student 登入後開申請，可正常選設備及前往 Details。
- `Validate and Next` 目前會顯示明確 TODO，並保留草稿；若要看 Review／Receipt 版面，使用上方 **UI Preview only** 按鈕。它不表示驗證通過，也不產生案件。
- Receipt 預覽顯示 `NOT SUBMITTED`。`Confirm Submission (TODO)` 不會建立案件。
- Administrator 登入後可查實際通知（D0 為零）與兩筆待審核種子案件。
- 切換角色須 Log Out；學生不可透過程式導航取得管理員畫面。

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

1. 先共同確認 [Module Interface Table](docs/MODULE_INTERFACES.md) 與檔案 Ownership；新增 application／UI 介面是實作層提案，不是新增 Domain Model。
2. 每個 Java 檔同時只有一個 owner；其他人提出 Issue／PR 建議，不同時改 `MaintenanceRequest.java`、`RootPanel.java`。
3. Domain 契約改動必須先確認、更新文件、取得相依模組同意。維持五個 Domain Classes，不新增 Controller／Form／Notification 領域類別。
4. `allowDuplicate`、照片規則、摘要 Map 與 getter 是本輪修訂提案；匿名摘要授權未核准時只允許 Boolean 提醒。
5. core 方法未完成必須拋出 `FeatureNotImplementedException`；不得用固定成功、假案件編號、硬編碼通知或假空摘要掩蓋。
6. 每個模組自行測試；整合者負責核心流程回歸。Member E 可只補操作說明／截圖，不承擔核心介面或最終整合。

### Branch Naming Convention

`feat/demo-auth`、`feat/equipment-query`、`feat/request-validation`、`feat/duplicate-check`、`feat/request-creation`、`feat/admin-notifications`、`docs/installation-guide`、`fix/wizard-draft`。

### Commit Message Convention

使用 `feat:`、`fix:`、`test:`、`docs:`、`refactor:`、`chore:`，例如 `feat: validate optional JPEG and PNG photos`。一個 commit 解決一件事，請勿把未完成方法改成假成功以通過測試。

### Pull Request Workflow and Merge Rules

先同步 main → 建立分支 → 小範圍 commit → 執行 build/test → Push 自己分支 → GitHub 開 PR 到 main → 至少一位其他組員 review → owner 解決衝突 → 再測試 → Merge。避免直接在 main 開發；不 force-push main，不把衝突處理交給 Member E。

可在 GitHub 手動設定 main 分支保護與 review 要求；本交付未替你建立遠端或修改設定，也沒有建立 CI。

從解壓縮到首次 Push 的完整指令見 [GITHUB_WORKFLOW](docs/GITHUB_WORKFLOW.md)，待建立的 Issues 見 [ISSUES](docs/ISSUES.md)。

## Validation and Next Work

實際結果與環境限制見 [TEST_RESULTS](docs/TEST_RESULTS.md)。完成骨架測試不等於完成 AC01–12；後續工作、BR／AC／Scenario 對應與完成條件見 [TODO](docs/TODO.md)。

本課程說明要求程式與 UML 相互參照，AI 使用聲明需如實記錄；本骨架僅提供程式及畫面，不代替組員創作系統分析。見 [AI_USAGE](docs/AI_USAGE.md)。

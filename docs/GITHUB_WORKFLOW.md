# 從解壓縮到首次推上 GitHub

這些指令由你或組員自行執行。本交付沒有建立遠端 Repository、沒有 Push，也沒有替你建立本地 commit。

## 1. 解壓縮與驗證

先將 ZIP 放在自己選擇的工作資料夾。以下指令皆從 ZIP 所在資料夾開始。

Windows PowerShell：

```powershell
Expand-Archive -LiteralPath campus-maintenance-system.zip -DestinationPath .
cd campus-maintenance-system
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/test.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/run.ps1
```

macOS：

```bash
unzip campus-maintenance-system.zip
cd campus-maintenance-system
bash scripts/test.sh
bash scripts/run.sh
```

## 2. 初始化本地 Git 並建立第一個 commit

確認自己的 Git name/email 已設定；請用自己的資訊設定，勿提交設定檔或別人的身分。以下指令兩個平台都可用。

```bash
git init -b main
git status --short
git add .
git diff --cached --stat
git diff --cached
git commit -m "chore: bootstrap Java 21 Swing project skeleton"
```

commit 前確認只有程式、腳本與文件。`build/`、截圖、真實帳密、本機絕對路徑與原始課程文件不應進入版本控制。

## 3. 手動建立空白 GitHub Repository

在自己的 GitHub 帳號建立 `campus-maintenance-system`，選擇合適的可見性。因為本地已有 README／.gitignore，遠端初始不要再產生 README、License 或其他初始 commit，避免不必要的不同歷史。

將下列 `YOUR_ACCOUNT` 換成自己的帳號或組織。若使用 SSH，改成自己的 SSH remote URL。

```bash
git remote add origin https://github.com/YOUR_ACCOUNT/campus-maintenance-system.git
git remote -v
git push -u origin main
```

首次 Push 需自行完成 GitHub 驗證；不要把 token 放進 URL、原始碼、README 或 commit。本地 initial commit 推上 main 之後，日常開發都透過 feature branch 與 PR。

## 4. 組員取得專案

```bash
git clone https://github.com/YOUR_ACCOUNT/campus-maintenance-system.git
cd campus-maintenance-system
git switch main
git pull --ff-only origin main
git switch -c feat/request-validation
```

## 5. 日常分支、同步與 PR

```bash
git status --short
git add src/main/java/edu/campus/maintenance/domain/MaintenanceRequest.java
git commit -m "feat: validate required request fields"
git fetch origin
git merge origin/main
# 解決衝突後重新執行 scripts/test；不要忽略其他人的介面改動
git push -u origin feat/request-validation
```

到 GitHub 從此 feature branch 開 PR，base 選 main，填寫內建 PR template、Issue、BR／AC、測試證據與未完成項目。至少一位其他組員 review 後再合併。合併前 main 有更新時，回分支同步並重跑測試。

```bash
git switch main
git pull --ff-only origin main
git switch -c feat/next-small-task
```

有尚未提交的修改時，先自行 commit 或處理，再切分支。不要用 `git reset --hard` 或 force push 來跳過衝突。衝突由該檔 owner 與整合者處理；Member E 不負責複雜 merge。

## 6. Merge Rules

- 建議 main 啟用 PR 與至少一位 reviewer；是否可設定依帳號／Repository 實際權限決定。
- 一個 PR 一項可驗證功能；shared contract 的 PR 先於相依功能。
- 不直接在 main 開發；不 force-push main；不將 build 產物或真實帳密提交。
- Domain API／狀態字串／摘要權限有改動時，先更新契約並通知相依模組。
- 本版 TODO 防假成功測試在功能完成後應被正向與反向業務測試取代；不能只刪 guard 而不驗證需求。
- 建議採 squash merge 或一般 merge，由小組統一；不在本骨架預設遠端設定。

## 建議 commit／PR 順序

1. `chore: bootstrap ...`：本次骨架與文件。
2. 共同介面決策：正式保存／取消 callback／通知結果，先獨立 PR。
3. 設備／帳號／UI 葉節點的小範圍改善，可平行。
4. 必填／照片 → duplicate／摘要（有授權才接）→ 最終重驗／建案。
5. 儲存後通知 → 真正回執 → 跨角色回歸與安裝說明。

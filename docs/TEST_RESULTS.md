# 實際編譯與測試結果

日期：2026-12-09（Asia/Taipei）。這是骨架驗證，不是完整 AC01–12 的完成證明。

## 環境與執行

- 作業系統：Windows；JDK 21.0.6（實際 java／javac 版本）。
- 編譯：`javac --release 21 -encoding UTF-8`，class major version **65**，JAR 指定 Main-Class。
- 無 Maven、Gradle、JUnit 或下載依賴。
- Windows PowerShell 5.1 與 Windows Git Bash 的腳本均完成實際 build／test。
- ZIP 已解壓到另含中文與空格的路徑，以文件中的 PowerShell 指令重新編譯／測試，192 項檢查及 --check 再次通過。
- Swing 主視窗已啟動，實際截圖檢查基本配置；GUI smoke 自動切換 9 個畫面並關閉。

## 實際輸出

```text
BUILD_OK target=Java21 jar=build/campus-maintenance-system.jar
PASS Model signatures / visibility / inheritance
PASS Fixtures / sessions / drafts / explicit TODO boundaries
Not Implemented: TODO: MaintenanceRequest.validateRequiredFields 尚未實作；未建立案件，也未發送通知。
Not Implemented: TODO: Student.submitRequest 尚未實作；未建立案件，也未發送通知。
PASS Swing panels / role guards / CardLayout / button actions
ALL_TESTS_PASSED assertions=192
BOOT_OK users=4 equipment=6 requests=7
GUI_SMOKE_OK visible=true screens=9 no_request_created=true
```

TODO 訊息是預期的開發邊界，測試明確確認它會阻擋正常送出。這不表示驗證、建案或通知已完成。

## 已驗證範圍

| 項目 | 結果 | 證據／限制 |
| --- | --- | --- |
| Main／Test 編譯、JAR 打包 | 通過 | 真正 JDK 21；不是只以較新 JDK 宣稱相容 |
| Main Application 啟動 | 通過 | --check 載入 D0，4 使用者／6 設備／7 案件 |
| Swing 顯示 | 通過 | Windows 有 GUI 環境，主視窗 visible=true，實際 PNG 檢視 |
| 畫面切換 | 通過 | CardLayout、學生／管理員角色限制，九畫面導航 |
| 按鈕與欄位串接 | 通過 | Submit Maintenance Request、設備 combo、Next、Validate and Next、Confirm TODO、auto-fill |
| Domain API 契約 | 通過 | Reflection 檢查 private／public、繼承、Boolean／String／LocalDateTime、static、參數與 summary 泛型 |
| D0 一致性 | 通過 | 六狀態、同一 Equipment／Student reference、待審核僅 001／007，通知各 0 |
| 不能假成功 | 通過 | 未完成方法拋明確例外；無新增案件／通知，Receipt NOT SUBMITTED |
| Git Bash 腳本 | 通過 | 在 Windows 實際執行；修正 Windows 與 Unix classpath 分隔符號 |
| macOS／Linux 原生環境 | 未驗證 | 提供 Bash 腳本，但沒有在這兩個作業系統執行；字型與視窗仍需組員當地確認 |
| 完整 UC01、AC01–12、SC01–20 | 未完成／未執行完整驗收 | 核心業務邏輯與真實成功流程仍 TODO；不能引用 192 個骨架斷言代替功能完成證據 |
| 遠端 Repository／Push／PR／CI | 未執行 | 僅提供文件、模板及建議；沒有任何遠端變更 |

## 交付包檢查

- ZIP 不含 build、.git、IDE 設定、真實帳密、本機絕對路徑或原始課程附件。
- README 的四組帳密是規格明定的虛構 Demo fixture，非真實登入憑證。
- 程式與腳本均為可編輯文字檔；ZIP 根目錄為 campus-maintenance-system。
- 實際測試過的程式版本與 ZIP 內程式相同；如下載後修改，請重新跑 scripts/test。

## 已發現並修正

Unix 的冒號 classpath 不可直接傳給 Windows JVM。test.sh 現在偵測 Windows_NT 用分號，macOS／Linux 保留冒號；修正後已在 Git Bash 重新通過。未把 Windows 的成功當作 macOS 已測試。

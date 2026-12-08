# 規格基準、差異與待確認契約

## 採用來源

1. `UC01_擴充版_UML系統規格書.docx`：§5 BR01–11、§6–7 Domain Model、附錄 A S-1–4／E1–5、附錄 C AC01–12／待確認事項。
2. `系統功能與Demo展示規格書.docx`：13 畫面、20 個 Scenario、第五章 D0 測試資料。
3. `期末專題說明 2026.pptx`：提供繳交與課程背景，不擴大系統功能。

未把原始 DOCX／PPTX 複製進 Repository，以免誤將課程文件或分析成果當成本骨架產出。文件名稱為可攜名稱，沒有本機絕對路徑。

| 衝突／不確定處 | 採用依據與處理 |
| --- | --- |
| 舊 `class_diagram_uc01_v3.png` 使用 `IssueCategory`／`RepairStatus`、沒有 allowDuplicate | 本輪 DOCX 明定 String，`Student.submitRequest` 使用 category:String 與 allowDuplicate:Boolean；舊圖不覆蓋新規格，圖由組員另行同步 |
| 使用者提到 IssueCategory／RepairStatus 型別 | 本輪規格實際型別為 String；提供 `IssueCategories`／`RepairStatuses` constants utility，不新增 Enum 或 Domain Class |
| UML Boolean | Java API 保留 `Boolean` wrapper；void 用 Java `void`；LocalDateTime 用 `java.time.LocalDateTime` |
| Domain 方法未實作 | 拋 `FeatureNotImplementedException`。規格所述驗證失敗 null 只適用未來完成的 submitRequest；目前不是以 null 假裝已驗證 |
| Constructor／fixture factory／補充 getter | 明確標為 implementation supplement；fixture 匯入不是 UC01 建案，不能在提交按鈕呼叫 |
| student、equipment 關聯 | Java 需要 reference fields 實現 UML association；不另外儲存 location |
| 候選物件 | ID／requestDate／repairStatus 都是 null，不入正式集合；不新增 DRAFT／CANCELLED／VALIDATING |
| 匿名摘要授權 | 原檔 C.1 待核准；`approvedSummaries` 預設阻擋，UI 警告只保留有／無未結案。不得傳他人完整物件、總數或分組 |
| 五個 Domain Classes 限制 | `domain` 僅五個類別；SessionContext、RequestFlow、MemoryStore、RequestDraft、UI 類別皆為實作層，不加入分析 Class Diagram |
| 存取與通知失敗政策 | 原規格未定義回滾／補送／重試；留待確認，回執不得硬寫全部成功 |
| 永久資料、圖庫、完整帳號安全 | 本次僅離線記憶體 Demo，不新增此類功能；停止程式即重設資料 |

## 已實作的共同層提案（可編譯，仍需小組確認採用）

- 單一 `MemoryStore.shared()`，由 `DemoData.reset()` 啟動載入。
- `SessionContext` 管理目前 User；角色由實際 subtype 識別。User.logout 不持有 session；SessionContext 同時清除登入者。
- `RequestDraft` 屬 UI 暫存，修改內容或回上一步重設重複同意。
- `RequestFlow` 是 application adapter，不是新增 Controller Domain Class；保留 domain API 名稱與型別。
- 正式寫入、唯一編號原子性、送出中狀態、照片預覽完整綁定及取消 callback 尚待完成；介面協調不能視為已完成需求。

## 不可改動的行為契約

最終確認重新驗證 → 唯一 ID／建案時間／PENDING_REVIEW → 儲存 → 所有管理員站內通知 → 實際回執。修改／驗證失敗／取消不得留案件或通知。待審核清單只做狀態篩選，沒有 addToPendingList。通知、審核、派工與 Technician 的範圍不得混淆。

新增／變更 public 介面時，在 PR 記錄「來源、提案或已確認、相依模組、同步文件」。禁止默默更改既定契約。

# 後續待實作 Checklist

所有項目以實際程式與測試為準。骨架可跑不等於完整 UC01；下面未勾選項目均未驗收。沒有新增 UC04–06 的完整功能。

## 已接好的骨架

- [x] JDK 21 編譯、啟動入口與無外部依賴的 build/test/run。
- [x] 五個 Domain Classes 的屬性、繼承、關聯與方法簽章。
- [x] 單一 D0：2 Student、2 Administrator、6 Equipment、7 既有案件、6 狀態。
- [x] 最小 Demo 登入／分流、登出、設備查詢與詳情。
- [x] UI 暫存、身分帶入、當次聯絡修改不回寫帳號、四步驟版面。
- [x] 管理員待審核動態查詢（D0 2 筆）與實際通知集合讀取（D0 0 筆）。
- [x] TODO 明確失敗；成功回執未接好前保持 NOT SUBMITTED。

## 共同介面先確認

- [ ] MemoryStore 正式儲存與唯一 ID 檢查須使用同一來源；定義原子性及避免重複提交方式。
- [x] `Student.cancelDraft()` 保留 UML 介面，`RequestFlow` 清除當次 UI `RequestDraft`，`RootPanel` 更新預覽與畫面。
- [ ] 確認 void 通知方法的實際執行結果如何傳給 Receipt UI；部分失敗政策不得自行假設。
- [ ] 確認摘要新增授權；未核准維持僅 Boolean，不阻塞其餘主流程。

## BR／AC／Scenario 對應

| 待完成工作 | Rule／AC | 驗證方式與完成條件 |
| --- | --- | --- |
| 必填驗證與缺漏提示 | BR02／AC03 | SC02、SC12；有效 Equipment、固定分類、trim 描述；失敗零案件／通知 |
| 照片格式／讀取／解碼／預覽 | BR04／AC04、AC05 | SC03、SC14、SC16；jpg/jpeg/png 大小寫、空附件、偽裝、損毀、最終失效 |
| 重複查詢 | BR05／AC06 | SC04、SC05、SC11、SC20；同 equipmentId 且 PENDING_REVIEW／APPROVED／PENDING／IN_PROGRESS；排除 COMPLETED／REJECTED |
| 授權匿名摘要 | BR06／AC07 | SC19、SC20；三欄 Map、count Integer、總數加總；不得送他人完整案件給學生 UI；未核准只有 Boolean |
| 返回／修改／重複確認 | BR07／AC08 | SC04–06、SC15；返回保留資料、重設同意，仍送出後也要預覽與最終確認 |
| 完整取消流程 | BR11／AC09 | SC07、SC08；確認放棄清草稿與預覽；取消放棄回原步驟，不產生案件／通知 |
| 最終重驗與建案 | BR07、BR08／AC10、AC12 | SC01、SC02、SC15–17；必填／照片／新重複重驗，唯一 ID、LocalDateTime、PENDING_REVIEW；一次有效提交一筆 |
| 儲存後所有管理員通知 | BR10／AC11、AC12 | SC09、SC17；A001／A002 各一次；不寄 Email，不新增 Notification Domain Class |
| 真正回執串接 | BR08／AC10 | SC01、SC05；RootPanel 保存實際 request 及通知結果後才導向 Receipt，與正式紀錄一致 |
| 新案自動出現在待審核查詢 | BR09／AC11 | SC10；完成提交後 2→3；無獨立 pending list、無 addToPendingList |
| 跨角色／完整回歸 | 全部 BR、AC、S-1–4、E1–5 | SC01–SC20；表格紀錄實際結果、版本與證據；不以骨架 smoke test 充當完成品驗收 |

## 不可用來趕工的替代方式

- 不把 TODO 方法改成固定 true／false、null、空清單或假成功。
- 不在預覽就呼叫 createRequest，不先分配正式 ID／狀態。
- 不跳過最終照片／必填／重複檢查，不把 Submit Anyway 當成正式提交。
- 不將 COMPLETED／REJECTED 當成未結案，不混淆 PENDING 與 PENDING_REVIEW。
- 不新增 DRAFT、CANCELLED、VALIDATING、urgencyLevel 或獨立 PendingList。
- 不為展示額外實作完整審核、派工、Technician 工作台。

## 測試演進與骨架基線

- 目前 `SkeletonTest` 明確斷言未完成的方法會拋 TODO。每完成一個方法，須同步把對應 guard 改成真正的正向、反向及副作用測試；其餘 TODO guard 保留。不要僅刪除測試讓功能假裝完成。
- 骨架基線已於 Windows JDK 21 驗證通過（`ALL_TESTS_PASSED assertions=192`、`BOOT_OK users=4 equipment=6 requests=7`、`GUI_SMOKE_OK visible=true screens=9`；macOS／Linux 原生環境尚未驗證）。
- 未來成功 D-N 提交後才應得到案件 `7→8`、待審核 `2→3`、A001／A002 通知各 `0→1`；本骨架目前仍是 `7、2、0、0`。

---

## 建議分工與 GitHub Issues（I01–I12）

> 以下為初步任務拆解與檔案 Ownership 建議，小組可依能力與時間調整，避免多人同時編輯同一支 Domain 檔。

| Issue | 建議 owner／branch | 主要檔案 | 驗收條件 |
| --- | --- | --- | --- |
| I01 Confirm shared implementation contracts | Member D；`docs/shared-contracts` | `DESIGN.md`、`MemoryStore`、`RequestFlow` | 寫入／唯一 ID 原子性、取消 callback、通知結果資料明定 |
| I02 Validate model and updated Class Diagram signatures | Member A；`test/model-contracts` | domain 契約測試、`DESIGN.md` | 五類別、String、Boolean、static 與 getter 一致 |
| I03 Improve Login and Equipment UI | Member A；`feat/demo-auth-equipment` | `LoginPanel`、`EquipmentStepPanel`、`User`、`Equipment` | AC01／02 對應基本資料與篩選；角色限制維持 |
| I04 Implement required field validation | Member B；`feat/request-validation` | `MaintenanceRequest`、`RequiredFieldsDialog` | AC03：缺設備／分類／全空白描述阻擋，保留資料 |
| I05 Implement photo validation and preview | Member B；`feat/photo-validation` | `MaintenanceRequest`、`DetailsStepPanel`、`InvalidPhotoDialog` | AC04／05：大小寫、空附件、偽裝、損毀、不可讀；先驗證再預覽 |
| I06 Implement duplicate detection | Member B；`feat/duplicate-check` | `MaintenanceRequest`、`DuplicateRequestDialog` | AC06：同 ID＋四種未結案；排除已結案／不同設備 |
| I07 Confirm and implement authorized summary | Member B；`feat/authorized-summary` | `MaintenanceRequest`、`RequestFlow`、`DuplicateRequestDialog` | 先有授權決定；AC07 三欄 Map／Integer count、不洩他人資料；未核准維持 Boolean |
| I08 Complete wizard back, cancel and consent lifecycle | Member C；`feat/wizard-draft` | `RequestDraft`、`RootPanel`、`Student.cancelDraft` | AC08／09：保留、重設同意、確認取消清除；不建案不通知；`Student.java` 與 B 協調交接 |
| I09 Implement final revalidation and creation | Member B；`feat/request-creation` | `Student`、`MaintenanceRequest`、`MemoryStore` | AC10／12：最終重驗、唯一 ID／時間／狀態，儲存一次、失敗零副作用 |
| I10 Implement notifications and real receipt binding | Member A（Administrator）＋Member D（串接）；`feat/admin-notifications` | `Administrator`、`RootPanel`、`ReceiptStepPanel` | AC11／12：所有管理員各一次；實際通知結果；已保存案件才顯示成功 |
| I11 Run integrated Demo regression | Member D；`test/uc01-regression` | `src/test`、驗收紀錄 | SC01–SC20 實際紀錄；正向與反向測試取代已完成項目的 TODO guard |
| I12 Verify installation instructions and capture two screens | Member E；`docs/installation-evidence` | 安裝驗證補充、截圖附件（不修改 `src`） | 約 2–3 小時；依既定步驟重跑、記錄結果與兩張截圖 |

### 檔案 Ownership 原則

- **Member A**：`User`、`Equipment`、`Administrator`；登入、設備與管理員查詢畫面。
- **Member B**：`MaintenanceRequest` 與 `Student.submitRequest`；核心驗證、查重及建案（依 I04 → I05 → I06 → I07／I09 順序進行）。
- **Member C**：`RequestDraft`、Details／Review／Receipt 等 UI 葉節點；`Student.cancelDraft` 以獨立 PR 交接，不與 B 同時編輯 `Student.java`。
- **Member D**：`Main`、`MemoryStore`、`SessionContext`、`RequestFlow`、`RootPanel`、`RequestWizardPanel`；最終整合與 regression。
- **Member E**：操作說明補充與指定截圖；不改 `src`、資料種子、核心流程或整合檔。

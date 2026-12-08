# 建議建立的 GitHub Issues

這是待建立清單，尚未替你發佈任何 Issue。Owner 為初步檔案 Ownership 建議，小組確認能力與時間後再調整；不要讓多人同時修改相同 Domain 檔。

| Issue | 建議 owner／branch | 主要檔案 | 驗收條件 |
| --- | --- | --- | --- |
| I01 Confirm shared implementation contracts | Member D；docs/shared-contracts | MODULE_INTERFACES、MemoryStore、RequestFlow | 寫入／唯一 ID 原子性、取消 callback、通知結果資料明定；其他模組可依簽章工作 |
| I02 Validate model and updated Class Diagram signatures | Member A；test/model-contracts | domain 契約測試、SPEC_DECISIONS | 五類別、String、Boolean、static 與 getter 一致；不代組員創作 UML |
| I03 Improve Login and Equipment UI | Member A；feat/demo-auth-equipment | LoginPanel、EquipmentStepPanel、User、Equipment | AC01／02 對應基本資料與篩選；角色限制維持 |
| I04 Implement required field validation | Member B；feat/request-validation | MaintenanceRequest、RequiredFieldsDialog | AC03：缺設備／分類／全空白描述阻擋，保留資料 |
| I05 Implement photo validation and preview | Member B；feat/photo-validation | MaintenanceRequest、DetailsStepPanel、InvalidPhotoDialog | AC04／05：大小寫、空附件、偽裝、損毀、不可讀；先驗證再預覽 |
| I06 Implement duplicate detection | Member B；feat/duplicate-check | MaintenanceRequest、DuplicateRequestDialog | AC06：同 ID＋四種未結案；排除已結案／不同設備 |
| I07 Confirm and implement authorized summary | Member B；feat/authorized-summary | MaintenanceRequest、RequestFlow、DuplicateRequestDialog | 先有授權決定；AC07 三欄 Map／Integer count、不洩他人資料；未核准維持 Boolean |
| I08 Complete wizard back, cancel and consent lifecycle | Member C；feat/wizard-draft | RequestDraft、RootPanel、Student.cancelDraft | AC08／09：保留、重設同意、確認取消清除；不建案不通知；Student.java 與 owner 協調交接 |
| I09 Implement final revalidation and creation | Member B；feat/request-creation | Student、MaintenanceRequest、MemoryStore | AC10／12：最終重驗、唯一 ID／時間／狀態，儲存一次、失敗零副作用 |
| I10 Implement notifications and real receipt binding | Member A（Administrator）＋Member D（串接）；feat/admin-notifications | Administrator、RootPanel、ReceiptStepPanel | AC11／12：所有管理員各一次；實際通知結果；已保存案件才顯示成功 |
| I11 Run integrated Demo regression | Member D；test/uc01-regression | test、TEST_RESULTS | SC01–SC20 實際紀錄；正向與反向測試取代已完成項目的 TODO guard |
| I12 Verify installation instructions and capture two screens | Member E；docs/installation-evidence | docs/安裝驗證補充、截圖附件（不修改 src） | 約 2–3 小時；依既定步驟重跑、記錄結果與兩張截圖；延遲不影響編譯／核心驗收 |

## 檔案 Ownership 原則

- Member A：User、Equipment、Administrator；登入、設備與管理員查詢畫面。
- Member B：MaintenanceRequest 與 Student.submitRequest；核心驗證、查重及建案。
- Member C：RequestDraft、Details／Review 等 UI 葉節點；Student.cancelDraft 以獨立 PR 向 Student owner 提交，不能和 B 同時編輯。
- Member D：Main、MemoryStore、SessionContext、RequestFlow、RootPanel、RequestWizardPanel；最終整合與 regression。這些檔案不開放多人同時修改。
- Member E：操作說明的補充與指定的少量手動證據；不改 Domain、骨架資料、核心流程或整合檔。

跨檔任務可拆 PR。大型 `MaintenanceRequest.java` 的變更依 I04 → I05 → I06 → I07／I09 順序交由同一 owner，其他組員先做不依賴實作完成的 UI 或測試輸入。

IF NOT EXISTS (SELECT 1 FROM announcement WHERE announcement_id = 'ANN-LOCAL-001')
BEGIN
    INSERT INTO announcement (
        announcement_id,
        title,
        summary,
        content,
        target_audience,
        effective_from,
        effective_to,
        workflow_state,
        created_by,
        updated_by,
        created_at,
        updated_at
    ) VALUES (
        'ANN-LOCAL-001',
        N'核心系統維護公告',
        N'本週六凌晨 01:00 至 03:00 進行批次主機維護。',
        N'批次主機與相關查詢服務將於本週六凌晨進行例行維護，期間部分跨系統查詢可能延遲。',
        N'ALL',
        DATEADD(DAY, -1, SYSDATETIMEOFFSET()),
        DATEADD(DAY, 7, SYSDATETIMEOFFSET()),
        N'PUBLISHED',
        'E123456',
        'E123456',
        SYSDATETIMEOFFSET(),
        SYSDATETIMEOFFSET()
    );
END;

IF NOT EXISTS (SELECT 1 FROM announcement WHERE announcement_id = 'ANN-LOCAL-002')
BEGIN
    INSERT INTO announcement (
        announcement_id,
        title,
        summary,
        content,
        target_audience,
        effective_from,
        effective_to,
        workflow_state,
        created_by,
        updated_by,
        created_at,
        updated_at
    ) VALUES (
        'ANN-LOCAL-002',
        N'新版 EIP 首頁試用通知',
        N'入口首頁已開放本地驗證，可測試待辦整合、公告與個人化排序。',
        N'新版 EIP 已開放內部驗證，請優先確認首頁待辦、公告焦點與快速入口的可用性，並回報搜尋與權限問題。',
        N'ALL',
        DATEADD(HOUR, -6, SYSDATETIMEOFFSET()),
        DATEADD(DAY, 14, SYSDATETIMEOFFSET()),
        N'PUBLISHED',
        'E123456',
        'E123456',
        SYSDATETIMEOFFSET(),
        SYSDATETIMEOFFSET()
    );
END;

IF NOT EXISTS (SELECT 1 FROM announcement WHERE announcement_id = 'ANN-LOCAL-003')
BEGIN
    INSERT INTO announcement (
        announcement_id,
        title,
        summary,
        content,
        target_audience,
        effective_from,
        effective_to,
        workflow_state,
        created_by,
        updated_by,
        created_at,
        updated_at
    ) VALUES (
        'ANN-LOCAL-003',
        N'資訊安全提醒',
        N'請於月底前完成密碼更新與 MFA 設定確認。',
        N'請所有同仁於月底前完成密碼更新，並確認多因子驗證裝置可正常使用，以符合最新資訊安全政策。',
        N'ALL',
        DATEADD(DAY, -2, SYSDATETIMEOFFSET()),
        DATEADD(DAY, 10, SYSDATETIMEOFFSET()),
        N'PUBLISHED',
        'E123456',
        'E123456',
        SYSDATETIMEOFFSET(),
        SYSDATETIMEOFFSET()
    );
END;
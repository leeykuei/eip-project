IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'employee_identity') AND name = 'last_login_at' AND system_type_id = TYPE_ID(N'datetime2'))
	ALTER TABLE employee_identity ALTER COLUMN last_login_at DATETIMEOFFSET(6) NULL;

IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'business_role_assignment') AND name = 'effective_from' AND system_type_id = TYPE_ID(N'datetime2'))
BEGIN
	IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'business_role_assignment') AND name = 'uq_role_assignment_period')
		DROP INDEX uq_role_assignment_period ON business_role_assignment;

	ALTER TABLE business_role_assignment ALTER COLUMN effective_from DATETIMEOFFSET(6) NOT NULL;

	IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'business_role_assignment') AND name = 'uq_role_assignment_period')
		CREATE UNIQUE INDEX uq_role_assignment_period ON business_role_assignment (employee_id, role_code, effective_from);
END;

IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'business_role_assignment') AND name = 'effective_to' AND system_type_id = TYPE_ID(N'datetime2'))
	ALTER TABLE business_role_assignment ALTER COLUMN effective_to DATETIMEOFFSET(6) NULL;

IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'sync_status') AND name = 'last_success_at' AND system_type_id = TYPE_ID(N'datetime2'))
	ALTER TABLE sync_status ALTER COLUMN last_success_at DATETIMEOFFSET(6) NULL;

IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'sync_status') AND name = 'last_attempt_at' AND system_type_id = TYPE_ID(N'datetime2'))
	ALTER TABLE sync_status ALTER COLUMN last_attempt_at DATETIMEOFFSET(6) NULL;

IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'todo_item') AND name = 'due_at' AND system_type_id = TYPE_ID(N'datetime2'))
	ALTER TABLE todo_item ALTER COLUMN due_at DATETIMEOFFSET(6) NULL;

IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'todo_item') AND name = 'source_updated_at' AND system_type_id = TYPE_ID(N'datetime2'))
	ALTER TABLE todo_item ALTER COLUMN source_updated_at DATETIMEOFFSET(6) NOT NULL;

IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'announcement') AND name = 'effective_from' AND system_type_id = TYPE_ID(N'datetime2'))
	ALTER TABLE announcement ALTER COLUMN effective_from DATETIMEOFFSET(6) NULL;

IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'announcement') AND name = 'effective_to' AND system_type_id = TYPE_ID(N'datetime2'))
	ALTER TABLE announcement ALTER COLUMN effective_to DATETIMEOFFSET(6) NULL;

IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'announcement') AND name = 'created_at' AND system_type_id = TYPE_ID(N'datetime2'))
BEGIN
	DECLARE @announcement_created_at_default sysname;
	DECLARE @announcement_created_at_sql NVARCHAR(MAX);
	SELECT @announcement_created_at_default = dc.name
	FROM sys.default_constraints dc
	JOIN sys.columns c ON c.object_id = dc.parent_object_id AND c.column_id = dc.parent_column_id
	WHERE dc.parent_object_id = OBJECT_ID(N'announcement') AND c.name = 'created_at';

	IF @announcement_created_at_default IS NOT NULL
	BEGIN
		SET @announcement_created_at_sql = N'ALTER TABLE announcement DROP CONSTRAINT ' + QUOTENAME(@announcement_created_at_default);
		EXEC sp_executesql @announcement_created_at_sql;
	END;

	ALTER TABLE announcement ALTER COLUMN created_at DATETIMEOFFSET(6) NOT NULL;
	ALTER TABLE announcement ADD CONSTRAINT df_announcement_created_at DEFAULT SYSDATETIMEOFFSET() FOR created_at;
END;

IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'announcement') AND name = 'updated_at' AND system_type_id = TYPE_ID(N'datetime2'))
BEGIN
	DECLARE @announcement_updated_at_default sysname;
	DECLARE @announcement_updated_at_sql NVARCHAR(MAX);
	SELECT @announcement_updated_at_default = dc.name
	FROM sys.default_constraints dc
	JOIN sys.columns c ON c.object_id = dc.parent_object_id AND c.column_id = dc.parent_column_id
	WHERE dc.parent_object_id = OBJECT_ID(N'announcement') AND c.name = 'updated_at';

	IF @announcement_updated_at_default IS NOT NULL
	BEGIN
		SET @announcement_updated_at_sql = N'ALTER TABLE announcement DROP CONSTRAINT ' + QUOTENAME(@announcement_updated_at_default);
		EXEC sp_executesql @announcement_updated_at_sql;
	END;

	ALTER TABLE announcement ALTER COLUMN updated_at DATETIMEOFFSET(6) NOT NULL;
	ALTER TABLE announcement ADD CONSTRAINT df_announcement_updated_at DEFAULT SYSDATETIMEOFFSET() FOR updated_at;
END;

IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'announcement_workflow_event') AND name = 'acted_at' AND system_type_id = TYPE_ID(N'datetime2'))
	ALTER TABLE announcement_workflow_event ALTER COLUMN acted_at DATETIMEOFFSET(6) NOT NULL;

IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'audit_event') AND name = 'occurred_at' AND system_type_id = TYPE_ID(N'datetime2'))
BEGIN
	IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'audit_event') AND name = 'idx_audit_event_query')
		DROP INDEX idx_audit_event_query ON audit_event;

	IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'audit_event') AND name = 'idx_audit_event_occurred_at')
		DROP INDEX idx_audit_event_occurred_at ON audit_event;

	ALTER TABLE audit_event ALTER COLUMN occurred_at DATETIMEOFFSET(6) NOT NULL;

	IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'audit_event') AND name = 'idx_audit_event_query')
		CREATE INDEX idx_audit_event_query ON audit_event(category, event_type, employee_id, occurred_at DESC);

	IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'audit_event') AND name = 'idx_audit_event_occurred_at')
		CREATE INDEX idx_audit_event_occurred_at ON audit_event(occurred_at DESC);
END;

IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'dashboard_config_item') AND name = 'updated_at' AND system_type_id = TYPE_ID(N'datetime2'))
BEGIN
	DECLARE @dashboard_config_item_updated_at_default sysname;
	DECLARE @dashboard_config_item_updated_at_sql NVARCHAR(MAX);
	SELECT @dashboard_config_item_updated_at_default = dc.name
	FROM sys.default_constraints dc
	JOIN sys.columns c ON c.object_id = dc.parent_object_id AND c.column_id = dc.parent_column_id
	WHERE dc.parent_object_id = OBJECT_ID(N'dashboard_config_item') AND c.name = 'updated_at';

	IF @dashboard_config_item_updated_at_default IS NOT NULL
	BEGIN
		SET @dashboard_config_item_updated_at_sql = N'ALTER TABLE dashboard_config_item DROP CONSTRAINT ' + QUOTENAME(@dashboard_config_item_updated_at_default);
		EXEC sp_executesql @dashboard_config_item_updated_at_sql;
	END;

	ALTER TABLE dashboard_config_item ALTER COLUMN updated_at DATETIMEOFFSET(6) NOT NULL;
	ALTER TABLE dashboard_config_item ADD CONSTRAINT df_dashboard_config_item_updated_at DEFAULT SYSDATETIMEOFFSET() FOR updated_at;
END;
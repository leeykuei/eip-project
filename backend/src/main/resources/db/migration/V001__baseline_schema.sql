CREATE TABLE employee_identity (
    employee_id NVARCHAR(64) NOT NULL PRIMARY KEY,
    display_name NVARCHAR(128) NOT NULL,
    department_code NVARCHAR(32) NULL,
    email NVARCHAR(256) NULL,
    status NVARCHAR(32) NOT NULL,
    last_login_at DATETIME2 NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);

CREATE TABLE business_role_assignment (
    assignment_id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    employee_id NVARCHAR(64) NOT NULL,
    role_code NVARCHAR(64) NOT NULL,
    effective_from DATETIME2 NOT NULL,
    effective_to DATETIME2 NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_role_assignment_employee FOREIGN KEY (employee_id) REFERENCES employee_identity(employee_id)
);

CREATE UNIQUE INDEX uq_role_assignment_period
ON business_role_assignment (employee_id, role_code, effective_from);

CREATE TABLE user_session (
    session_id NVARCHAR(128) NOT NULL PRIMARY KEY,
    employee_id NVARCHAR(64) NOT NULL,
    issued_at DATETIME2 NOT NULL,
    last_activity_at DATETIME2 NOT NULL,
    expires_at DATETIME2 NOT NULL,
    status NVARCHAR(32) NOT NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_user_session_employee FOREIGN KEY (employee_id) REFERENCES employee_identity(employee_id)
);

CREATE TABLE sync_status (
    sync_status_id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    source_system NVARCHAR(64) NOT NULL,
    last_success_at DATETIME2 NULL,
    last_attempt_at DATETIME2 NULL,
    state NVARCHAR(32) NOT NULL,
    message NVARCHAR(512) NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_sync_status_source UNIQUE (source_system)
);

CREATE TABLE todo_item (
    todo_id NVARCHAR(128) NOT NULL PRIMARY KEY,
    source_system NVARCHAR(64) NOT NULL,
    source_reference_id NVARCHAR(128) NOT NULL,
    title NVARCHAR(256) NOT NULL,
    status NVARCHAR(32) NOT NULL,
    priority NVARCHAR(32) NOT NULL,
    assigned_employee_id NVARCHAR(64) NOT NULL,
    due_at DATETIME2 NULL,
    source_updated_at DATETIME2 NOT NULL,
    navigation_url NVARCHAR(512) NOT NULL,
    sync_status_id BIGINT NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_todo_employee FOREIGN KEY (assigned_employee_id) REFERENCES employee_identity(employee_id),
    CONSTRAINT fk_todo_sync_status FOREIGN KEY (sync_status_id) REFERENCES sync_status(sync_status_id),
    CONSTRAINT uq_todo_source_ref UNIQUE (source_system, source_reference_id)
);

CREATE TABLE announcement (
    announcement_id NVARCHAR(128) NOT NULL PRIMARY KEY,
    title NVARCHAR(256) NOT NULL,
    summary NVARCHAR(512) NULL,
    content NVARCHAR(MAX) NOT NULL,
    target_audience NVARCHAR(256) NULL,
    effective_from DATETIME2 NULL,
    effective_to DATETIME2 NULL,
    workflow_state NVARCHAR(32) NOT NULL,
    created_by NVARCHAR(64) NOT NULL,
    updated_by NVARCHAR(64) NOT NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_announcement_created_by FOREIGN KEY (created_by) REFERENCES employee_identity(employee_id),
    CONSTRAINT fk_announcement_updated_by FOREIGN KEY (updated_by) REFERENCES employee_identity(employee_id)
);

CREATE TABLE announcement_workflow_event (
    event_id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    announcement_id NVARCHAR(128) NOT NULL,
    from_state NVARCHAR(32) NOT NULL,
    to_state NVARCHAR(32) NOT NULL,
    acted_by NVARCHAR(64) NOT NULL,
    acted_at DATETIME2 NOT NULL,
    comment NVARCHAR(512) NULL,
    CONSTRAINT fk_announcement_event_announcement FOREIGN KEY (announcement_id) REFERENCES announcement(announcement_id),
    CONSTRAINT fk_announcement_event_actor FOREIGN KEY (acted_by) REFERENCES employee_identity(employee_id)
);

CREATE TABLE dashboard_config (
    configuration_id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    employee_id NVARCHAR(64) NOT NULL,
    role_preset_code NVARCHAR(64) NOT NULL,
    module_order NVARCHAR(MAX) NOT NULL,
    quick_link_order NVARCHAR(MAX) NOT NULL,
    updated_at DATETIME2 NOT NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_dashboard_config_employee FOREIGN KEY (employee_id) REFERENCES employee_identity(employee_id),
    CONSTRAINT uq_dashboard_config_employee UNIQUE (employee_id)
);

CREATE TABLE audit_event (
    audit_event_id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    event_type NVARCHAR(64) NOT NULL,
    employee_id NVARCHAR(64) NOT NULL,
    session_id NVARCHAR(128) NULL,
    resource_type NVARCHAR(64) NULL,
    resource_id NVARCHAR(128) NULL,
    result NVARCHAR(32) NOT NULL,
    occurred_at DATETIME2 NOT NULL,
    details_json NVARCHAR(MAX) NULL,
    CONSTRAINT fk_audit_event_employee FOREIGN KEY (employee_id) REFERENCES employee_identity(employee_id)
);

CREATE INDEX idx_audit_event_occurred_at ON audit_event(occurred_at DESC);
CREATE INDEX idx_todo_assigned_employee ON todo_item(assigned_employee_id);

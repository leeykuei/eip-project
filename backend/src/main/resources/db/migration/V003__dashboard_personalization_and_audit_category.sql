CREATE TABLE dashboard_config_item (
    config_item_id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    employee_id NVARCHAR(64) NOT NULL,
    item_type NVARCHAR(32) NOT NULL,
    item_code NVARCHAR(64) NOT NULL,
    sort_order INT NOT NULL,
    updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_dashboard_config_item_employee FOREIGN KEY (employee_id) REFERENCES employee_identity(employee_id),
    CONSTRAINT uq_dashboard_config_item UNIQUE (employee_id, item_type, item_code)
);

CREATE INDEX idx_dashboard_config_item_lookup
ON dashboard_config_item(employee_id, item_type, sort_order);

ALTER TABLE audit_event
ADD category NVARCHAR(32) NOT NULL CONSTRAINT df_audit_event_category DEFAULT 'OPERATIONAL';

CREATE INDEX idx_audit_event_query
ON audit_event(category, event_type, employee_id, occurred_at DESC);
CREATE TABLE quick_link (
    quick_link_id NVARCHAR(64) NOT NULL PRIMARY KEY,
    name NVARCHAR(128) NOT NULL,
    target_url NVARCHAR(512) NOT NULL,
    icon_key NVARCHAR(64) NULL,
    role_visibility NVARCHAR(256) NOT NULL,
    default_order INT NOT NULL
);

INSERT INTO quick_link (quick_link_id, name, target_url, icon_key, role_visibility, default_order)
VALUES
    ('workflow', 'Workflow', 'https://workflow.local/tasks', 'workflow', 'EMPLOYEE,MANAGER,ADMIN', 1),
    ('bpm', 'BPM', 'https://bpm.local/tasks', 'pending_actions', 'EMPLOYEE,MANAGER,ADMIN', 2),
    ('doc', 'Document', 'https://doc.local/inbox', 'description', 'EMPLOYEE,MANAGER,ADMIN', 3),
    ('audit', 'Audit Console', 'https://audit.local/events', 'verified_user', 'AUDITOR,SECURITY_AUDITOR,ADMIN', 4);

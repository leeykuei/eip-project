IF NOT EXISTS (SELECT 1 FROM employee_identity WHERE employee_id = 'E123456')
BEGIN
    INSERT INTO employee_identity (
        employee_id,
        display_name,
        department_code,
        email,
        status,
        last_login_at,
        created_at,
        updated_at
    ) VALUES (
        'E123456',
        'Alex Chen',
        'EIP',
        'alex.chen@local.test',
        'ACTIVE',
        NULL,
        SYSDATETIMEOFFSET(),
        SYSDATETIMEOFFSET()
    );
END;
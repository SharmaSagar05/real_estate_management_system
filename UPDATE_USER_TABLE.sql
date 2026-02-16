-- Add new columns to DEMO_USERS table
ALTER TABLE DEMO_USERS ADD (
    BLOCKED NUMBER(1) DEFAULT 0,
    ADMIN_PASSWORD VARCHAR2(50)
);

-- Update existing ADMIN users to have the special password
UPDATE DEMO_USERS 
SET ADMIN_PASSWORD = '1381',
    BLOCKED = 0
WHERE ROLE = 'ADMIN';

-- Update non-admin users to set blocked = 0
UPDATE DEMO_USERS 
SET BLOCKED = 0
WHERE ROLE != 'ADMIN' OR ROLE IS NULL;

COMMIT;

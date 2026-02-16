-- Create Admin User
-- Username: admin
-- Password: admin (will be encrypted)
-- Admin Password: 1381

-- First, check if admin user already exists
SELECT USER_ID, USER_NAME, ROLE, ADMIN_PASSWORD, BLOCKED 
FROM DEMO_USERS 
WHERE UPPER(USER_NAME) = 'ADMIN';

-- If admin doesn't exist, insert a new admin user
-- Note: This password 'admin' is encrypted using BCrypt
-- You can change the username/password after creation
INSERT INTO DEMO_USERS (
    USER_ID, 
    USER_NAME, 
    PASSWORD, 
    ROLE, 
    ADMIN_USER, 
    ADMIN_PASSWORD, 
    BLOCKED, 
    CREATED_ON
) VALUES (
    DEMO_USERS_SEQ.NEXTVAL,
    'admin',
    '$2a$10$8eVQjR5VvVqXrCXQvOhKduXGJPn/BO.3mF/VKvQp3YKGZVVx5LMJG',  -- Password: "admin"
    'ADMIN',
    'Y',
    '1381',
    0,
    SYSDATE
);

COMMIT;

-- Verify the admin user was created
SELECT USER_ID, USER_NAME, ROLE, ADMIN_PASSWORD, BLOCKED, CREATED_ON
FROM DEMO_USERS 
WHERE UPPER(USER_NAME) = 'ADMIN';

-- If you need to update existing user to admin:
-- UPDATE DEMO_USERS 
-- SET ROLE = 'ADMIN',
--     ADMIN_USER = 'Y',
--     ADMIN_PASSWORD = '1381',
--     BLOCKED = 0
-- WHERE UPPER(USER_NAME) = 'yourusername';
-- COMMIT;

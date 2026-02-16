-- ========================================
-- Oracle Database Migration Script
-- Real Estate Management System - Role-Based Access Enhancement
-- ========================================

-- ========================================
-- 1. ADD ROLE COLUMN TO DEMO_USERS TABLE
-- ========================================

-- Add ROLE column to store user roles (ADMIN, SELLER, BUYER)
ALTER TABLE DEMO_USERS ADD ROLE VARCHAR2(20) DEFAULT 'BUYER' NOT NULL;

-- Update existing users - set ADMIN role for users with ADMIN_USER = 'Y'
UPDATE DEMO_USERS SET ROLE = 'ADMIN' WHERE ADMIN_USER = 'Y';

-- Update remaining users to BUYER (default role)
UPDATE DEMO_USERS SET ROLE = 'BUYER' WHERE ADMIN_USER = 'N' OR ADMIN_USER IS NULL;

-- Add check constraint to ensure only valid roles
ALTER TABLE DEMO_USERS ADD CONSTRAINT CHK_USER_ROLE CHECK (ROLE IN ('ADMIN', 'SELLER', 'BUYER'));

-- ========================================
-- 2. ADD SELLER_ID COLUMN TO REALTY TABLE
-- ========================================

-- Add SELLER_ID foreign key column to REALTY table
ALTER TABLE REALTY ADD SELLER_ID NUMBER;

-- Add foreign key constraint referencing DEMO_USERS
ALTER TABLE REALTY ADD CONSTRAINT FK_REALTY_SELLER 
    FOREIGN KEY (SELLER_ID) REFERENCES DEMO_USERS(USER_ID);

-- Optional: Create index for better query performance
CREATE INDEX IDX_REALTY_SELLER ON REALTY(SELLER_ID);

-- ========================================
-- 3. CREATE REALTY_REQUEST TABLE
-- ========================================

-- Create sequence for REALTY_REQUEST primary key
CREATE SEQUENCE REALTY_REQUEST_SEQ
    START WITH 1
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

-- Create REALTY_REQUEST table
CREATE TABLE REALTY_REQUEST (
    REQUEST_ID NUMBER PRIMARY KEY,
    REALTY_ID NUMBER NOT NULL,
    BUYER_ID NUMBER NOT NULL,
    STATUS VARCHAR2(20) DEFAULT 'PENDING' NOT NULL,
    REQUEST_DATE TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    REQUEST_TYPE VARCHAR2(20),
    COMMENTS VARCHAR2(500),
    
    -- Foreign key constraints
    CONSTRAINT FK_REQUEST_REALTY FOREIGN KEY (REALTY_ID) REFERENCES REALTY(ID),
    CONSTRAINT FK_REQUEST_BUYER FOREIGN KEY (BUYER_ID) REFERENCES DEMO_USERS(USER_ID),
    
    -- Check constraint for valid status values
    CONSTRAINT CHK_REQUEST_STATUS CHECK (STATUS IN ('PENDING', 'APPROVED', 'REJECTED'))
);

-- Create indexes for better query performance
CREATE INDEX IDX_REQUEST_REALTY ON REALTY_REQUEST(REALTY_ID);
CREATE INDEX IDX_REQUEST_BUYER ON REALTY_REQUEST(BUYER_ID);
CREATE INDEX IDX_REQUEST_STATUS ON REALTY_REQUEST(STATUS);
CREATE INDEX IDX_REQUEST_DATE ON REALTY_REQUEST(REQUEST_DATE);

-- ========================================
-- 4. GRANT PERMISSIONS (if needed)
-- ========================================

-- Grant permissions on new sequence
-- GRANT SELECT, ALTER ON REALTY_REQUEST_SEQ TO your_user;

-- Grant permissions on new table
-- GRANT SELECT, INSERT, UPDATE, DELETE ON REALTY_REQUEST TO your_user;

-- ========================================
-- VERIFICATION QUERIES
-- ========================================

-- Verify DEMO_USERS table structure
-- SELECT column_name, data_type, data_length, nullable, data_default
-- FROM user_tab_columns
-- WHERE table_name = 'DEMO_USERS'
-- ORDER BY column_id;

-- Verify REALTY table structure
-- SELECT column_name, data_type, data_length, nullable
-- FROM user_tab_columns
-- WHERE table_name = 'REALTY'
-- ORDER BY column_id;

-- Verify REALTY_REQUEST table structure
-- SELECT column_name, data_type, data_length, nullable, data_default
-- FROM user_tab_columns
-- WHERE table_name = 'REALTY_REQUEST'
-- ORDER BY column_id;

-- Verify constraints
-- SELECT constraint_name, constraint_type, search_condition
-- FROM user_constraints
-- WHERE table_name IN ('DEMO_USERS', 'REALTY', 'REALTY_REQUEST');

-- ========================================
-- ROLLBACK SCRIPT (USE WITH CAUTION!)
-- ========================================

/*
-- To rollback changes if needed:

-- Drop REALTY_REQUEST table and sequence
DROP TABLE REALTY_REQUEST CASCADE CONSTRAINTS;
DROP SEQUENCE REALTY_REQUEST_SEQ;

-- Remove SELLER_ID from REALTY table
ALTER TABLE REALTY DROP CONSTRAINT FK_REALTY_SELLER;
ALTER TABLE REALTY DROP COLUMN SELLER_ID;
DROP INDEX IDX_REALTY_SELLER;

-- Remove ROLE column from DEMO_USERS
ALTER TABLE DEMO_USERS DROP CONSTRAINT CHK_USER_ROLE;
ALTER TABLE DEMO_USERS DROP COLUMN ROLE;
*/

-- ========================================
-- SAMPLE DATA (OPTIONAL - FOR TESTING)
-- ========================================

/*
-- Insert sample SELLER user
INSERT INTO DEMO_USERS (USER_ID, USER_NAME, PASSWORD, ADMIN_USER, ROLE, CREATED_ON)
VALUES (DEMO_USERS_SEQ.NEXTVAL, 'seller1', '$2a$10$encrypted_password', 'N', 'SELLER', SYSDATE);

-- Insert sample BUYER user
INSERT INTO DEMO_USERS (USER_ID, USER_NAME, PASSWORD, ADMIN_USER, ROLE, CREATED_ON)
VALUES (DEMO_USERS_SEQ.NEXTVAL, 'buyer1', '$2a$10$encrypted_password', 'N', 'BUYER', SYSDATE);

COMMIT;
*/

-- ========================================
-- END OF MIGRATION SCRIPT
-- ========================================

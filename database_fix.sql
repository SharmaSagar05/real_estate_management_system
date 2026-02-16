-- ========================================
-- CORRECTED DATABASE MIGRATION SCRIPT
-- Real Estate Management System
-- Oracle Database - Safe to run multiple times
-- ========================================

-- ========================================
-- STEP 1: Fix DEMO_USERS ROLE Column
-- ========================================

-- 1.1: Update NULL roles to BUYER (MUST DO THIS FIRST!)
UPDATE DEMO_USERS SET ROLE = 'BUYER' WHERE ROLE IS NULL;
COMMIT;

-- 1.2: Add NOT NULL constraint to ROLE column
ALTER TABLE DEMO_USERS MODIFY ROLE VARCHAR2(20) DEFAULT 'BUYER' NOT NULL;

-- 1.3: Drop existing constraint if it exists (to avoid duplicate error)
BEGIN
    EXECUTE IMMEDIATE 'ALTER TABLE DEMO_USERS DROP CONSTRAINT CHK_USER_ROLE';
    DBMS_OUTPUT.PUT_LINE('Dropped existing CHK_USER_ROLE constraint');
EXCEPTION
    WHEN OTHERS THEN 
        DBMS_OUTPUT.PUT_LINE('No existing CHK_USER_ROLE constraint found');
END;
/

-- 1.4: Add check constraint for valid roles
ALTER TABLE DEMO_USERS ADD CONSTRAINT CHK_USER_ROLE 
CHECK (ROLE IN ('ADMIN', 'SELLER', 'BUYER'));

COMMIT;

-- ========================================
-- STEP 2: Fix REALTY_REQUEST Table
-- ========================================

-- 2.1: Add REQUEST_TYPE column if it doesn't exist
DECLARE
    v_count NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_count 
    FROM user_tab_columns 
    WHERE table_name = 'REALTY_REQUEST' AND column_name = 'REQUEST_TYPE';
    
    IF v_count = 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE REALTY_REQUEST ADD REQUEST_TYPE VARCHAR2(20)';
        DBMS_OUTPUT.PUT_LINE('Added REQUEST_TYPE column');
    ELSE
        DBMS_OUTPUT.PUT_LINE('REQUEST_TYPE column already exists');
    END IF;
END;
/

-- 2.2: Add COMMENTS column if it doesn't exist
DECLARE
    v_count NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_count 
    FROM user_tab_columns 
    WHERE table_name = 'REALTY_REQUEST' AND column_name = 'COMMENTS';
    
    IF v_count = 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE REALTY_REQUEST ADD COMMENTS VARCHAR2(500)';
        DBMS_OUTPUT.PUT_LINE('Added COMMENTS column');
    ELSE
        DBMS_OUTPUT.PUT_LINE('COMMENTS column already exists');
    END IF;
END;
/

-- 2.3: Modify REQUEST_DATE to TIMESTAMP
ALTER TABLE REALTY_REQUEST MODIFY REQUEST_DATE TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 2.4: Drop existing status constraint if it exists
BEGIN
    EXECUTE IMMEDIATE 'ALTER TABLE REALTY_REQUEST DROP CONSTRAINT CHK_REQUEST_STATUS';
    DBMS_OUTPUT.PUT_LINE('Dropped existing CHK_REQUEST_STATUS constraint');
EXCEPTION
    WHEN OTHERS THEN 
        DBMS_OUTPUT.PUT_LINE('No existing CHK_REQUEST_STATUS constraint found');
END;
/

-- 2.5: Add check constraint for REQUEST STATUS
ALTER TABLE REALTY_REQUEST ADD CONSTRAINT CHK_REQUEST_STATUS 
CHECK (STATUS IN ('PENDING', 'APPROVED', 'REJECTED'));

COMMIT;

-- ========================================
-- STEP 3: Create Indexes for Performance
-- ========================================

-- 3.1: Drop existing indexes if they exist
BEGIN
    EXECUTE IMMEDIATE 'DROP INDEX IDX_REALTY_SELLER';
    DBMS_OUTPUT.PUT_LINE('Dropped existing IDX_REALTY_SELLER');
EXCEPTION
    WHEN OTHERS THEN 
        DBMS_OUTPUT.PUT_LINE('No existing IDX_REALTY_SELLER found');
END;
/

BEGIN
    EXECUTE IMMEDIATE 'DROP INDEX IDX_REQUEST_REALTY';
    DBMS_OUTPUT.PUT_LINE('Dropped existing IDX_REQUEST_REALTY');
EXCEPTION
    WHEN OTHERS THEN 
        DBMS_OUTPUT.PUT_LINE('No existing IDX_REQUEST_REALTY found');
END;
/

BEGIN
    EXECUTE IMMEDIATE 'DROP INDEX IDX_REQUEST_BUYER';
    DBMS_OUTPUT.PUT_LINE('Dropped existing IDX_REQUEST_BUYER');
EXCEPTION
    WHEN OTHERS THEN 
        DBMS_OUTPUT.PUT_LINE('No existing IDX_REQUEST_BUYER found');
END;
/

BEGIN
    EXECUTE IMMEDIATE 'DROP INDEX IDX_REQUEST_STATUS';
    DBMS_OUTPUT.PUT_LINE('Dropped existing IDX_REQUEST_STATUS');
EXCEPTION
    WHEN OTHERS THEN 
        DBMS_OUTPUT.PUT_LINE('No existing IDX_REQUEST_STATUS found');
END;
/

-- 3.2: Create all indexes
CREATE INDEX IDX_REALTY_SELLER ON REALTY(SELLER_ID);
CREATE INDEX IDX_REQUEST_REALTY ON REALTY_REQUEST(REALTY_ID);
CREATE INDEX IDX_REQUEST_BUYER ON REALTY_REQUEST(BUYER_ID);
CREATE INDEX IDX_REQUEST_STATUS ON REALTY_REQUEST(STATUS);

COMMIT;

-- ========================================
-- STEP 4: Create Trigger for REALTY_REQUEST
-- ========================================

-- This ensures auto-increment works for REALTY_REQUEST
CREATE OR REPLACE TRIGGER REALTY_REQUEST_BI
BEFORE INSERT ON REALTY_REQUEST
FOR EACH ROW
BEGIN
    IF :NEW.ID IS NULL THEN
        SELECT REALTY_REQUEST_SEQ.NEXTVAL INTO :NEW.ID FROM dual;
    END IF;
END;
/

-- ========================================
-- VERIFICATION QUERIES
-- ========================================

PROMPT ========================================;
PROMPT Verification Results:;
PROMPT ========================================;

PROMPT;
PROMPT 1. DEMO_USERS Table Structure:;
SELECT column_name, data_type, nullable, data_default 
FROM user_tab_columns 
WHERE table_name = 'DEMO_USERS' 
ORDER BY column_id;

PROMPT;
PROMPT 2. REALTY_REQUEST Table Structure:;
SELECT column_name, data_type, nullable, data_default 
FROM user_tab_columns 
WHERE table_name = 'REALTY_REQUEST' 
ORDER BY column_id;

PROMPT;
PROMPT 3. All Constraints:;
SELECT constraint_name, constraint_type, search_condition 
FROM user_constraints 
WHERE table_name IN ('DEMO_USERS', 'REALTY_REQUEST')
ORDER BY table_name, constraint_name;

PROMPT;
PROMPT 4. All Indexes:;
SELECT index_name, table_name, column_name
FROM user_ind_columns 
WHERE table_name IN ('REALTY', 'REALTY_REQUEST')
ORDER BY table_name, index_name;

PROMPT;
PROMPT 5. Sample Data Check:;
SELECT USER_NAME, ROLE, ADMIN_USER FROM DEMO_USERS;

PROMPT;
PROMPT ========================================;
PROMPT Database Migration Completed Successfully!;
PROMPT ========================================;
PROMPT;
PROMPT Next Steps:;
PROMPT 1. Run: mvn clean install;
PROMPT 2. Run: mvn spring-boot:run;
PROMPT 3. Open: http://localhost:8080/custom-login;
PROMPT ========================================;

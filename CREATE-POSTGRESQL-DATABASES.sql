-- PostgreSQL Database Creation Script for MergeERP System
-- All services now use PostgreSQL with dedicated databases
-- Port Range: 9070-9089

-- Drop existing databases if they exist (optional - uncomment if needed)
-- DROP DATABASE IF EXISTS merge_erp_auth;
-- DROP DATABASE IF EXISTS merge_erp_user;
-- DROP DATABASE IF EXISTS merge_erp_school;
-- DROP DATABASE IF EXISTS merge_erp_teacher;
-- DROP DATABASE IF EXISTS merge_erp_student;
-- DROP DATABASE IF EXISTS merge_erp_parent;
-- DROP DATABASE IF EXISTS merge_erp_attendance;
-- DROP DATABASE IF EXISTS merge_erp_exam;
-- DROP DATABASE IF EXISTS merge_erp_grades;
-- DROP DATABASE IF EXISTS merge_erp_fee;
-- DROP DATABASE IF EXISTS merge_erp_library;
-- DROP DATABASE IF EXISTS merge_erp_assignment;
-- DROP DATABASE IF EXISTS merge_erp_utils;
-- DROP DATABASE IF EXISTS merge_erp_transport;
-- DROP DATABASE IF EXISTS merge_erp_document;
-- DROP DATABASE IF EXISTS merge_erp_notification;

-- Create all databases
CREATE DATABASE merge_erp_auth;
CREATE DATABASE merge_erp_user;
CREATE DATABASE merge_erp_school;
CREATE DATABASE merge_erp_teacher;
CREATE DATABASE merge_erp_student;
CREATE DATABASE merge_erp_parent;
CREATE DATABASE merge_erp_attendance;
CREATE DATABASE merge_erp_exam;
CREATE DATABASE merge_erp_grades;
CREATE DATABASE merge_erp_fee;
CREATE DATABASE merge_erp_library;
CREATE DATABASE merge_erp_assignment;
CREATE DATABASE merge_erp_utils;
CREATE DATABASE merge_erp_transport;
CREATE DATABASE merge_erp_document;
CREATE DATABASE merge_erp_notification;

-- Grant all privileges to postgres user (if using different user, change accordingly)
GRANT ALL PRIVILEGES ON DATABASE merge_erp_auth TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_user TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_school TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_teacher TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_student TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_parent TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_attendance TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_exam TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_grades TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_fee TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_library TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_assignment TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_utils TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_transport TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_document TO postgres;
GRANT ALL PRIVILEGES ON DATABASE merge_erp_notification TO postgres;

-- Verify databases were created
SELECT datname FROM pg_database WHERE datname LIKE 'merge_erp_%' ORDER BY datname;

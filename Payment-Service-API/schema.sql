-- Payment Service Database Schema
-- MERGE ERP - Payment Service API
-- Version: 1.0.0

-- Table: payment_transactions
CREATE TABLE IF NOT EXISTS payment_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transaction_id VARCHAR(255) NOT NULL UNIQUE,
    order_id VARCHAR(255) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    payment_status VARCHAR(50) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    dashboard_type VARCHAR(50) NOT NULL,
    purpose VARCHAR(50) NOT NULL,
    meta_data TEXT,
    school_id UUID,
    employee_id UUID,
    student_id UUID,
    parent_id UUID,
    payment_gateway_response TEXT,
    signature VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    failure_reason TEXT,
    receipt_url VARCHAR(500)
);

-- Indexes for payment_transactions
CREATE INDEX idx_transaction_id ON payment_transactions(transaction_id);
CREATE INDEX idx_order_id ON payment_transactions(order_id);
CREATE INDEX idx_school_id ON payment_transactions(school_id);
CREATE INDEX idx_purpose ON payment_transactions(purpose);
CREATE INDEX idx_status ON payment_transactions(payment_status);

-- Table: subscriptions
CREATE TABLE IF NOT EXISTS subscriptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    school_id UUID NOT NULL,
    plan_type VARCHAR(50) NOT NULL,
    plan_name VARCHAR(100) NOT NULL,
    plan_amount DECIMAL(10, 2),
    start_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    transaction_id UUID,
    max_students INTEGER,
    max_teachers INTEGER,
    features TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- Indexes for subscriptions
CREATE INDEX idx_subscription_school ON subscriptions(school_id);
CREATE INDEX idx_subscription_status ON subscriptions(status);

-- Table: salary_payments
CREATE TABLE IF NOT EXISTS salary_payments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    school_id UUID NOT NULL,
    employee_id UUID NOT NULL,
    employee_name VARCHAR(100),
    employee_code VARCHAR(50),
    month INTEGER NOT NULL,
    year INTEGER NOT NULL,
    basic_salary DECIMAL(10, 2) NOT NULL,
    allowances DECIMAL(10, 2),
    deductions DECIMAL(10, 2),
    net_salary DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    transaction_id UUID,
    paid_date TIMESTAMP,
    paid_by VARCHAR(100),
    salary_slip_url VARCHAR(500),
    remarks TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- Indexes for salary_payments
CREATE INDEX idx_salary_employee ON salary_payments(employee_id);
CREATE INDEX idx_salary_school ON salary_payments(school_id);
CREATE INDEX idx_salary_month_year ON salary_payments(month, year);
CREATE INDEX idx_salary_status ON salary_payments(status);

-- Table: fee_payments
CREATE TABLE IF NOT EXISTS fee_payments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    invoice_number VARCHAR(100) NOT NULL UNIQUE,
    school_id UUID NOT NULL,
    student_id UUID NOT NULL,
    student_name VARCHAR(100),
    student_roll_number VARCHAR(50),
    parent_id UUID NOT NULL,
    parent_name VARCHAR(100),
    fee_type VARCHAR(50) NOT NULL,
    academic_year VARCHAR(20),
    term VARCHAR(20),
    total_amount DECIMAL(10, 2) NOT NULL,
    discount DECIMAL(10, 2),
    late_fee DECIMAL(10, 2),
    paid_amount DECIMAL(10, 2) NOT NULL,
    due_amount DECIMAL(10, 2),
    status VARCHAR(20) NOT NULL,
    transaction_id UUID,
    paid_date TIMESTAMP,
    due_date TIMESTAMP,
    receipt_url VARCHAR(500),
    remarks TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- Indexes for fee_payments
CREATE INDEX idx_fee_student ON fee_payments(student_id);
CREATE INDEX idx_fee_parent ON fee_payments(parent_id);
CREATE INDEX idx_fee_school ON fee_payments(school_id);
CREATE INDEX idx_fee_invoice ON fee_payments(invoice_number);
CREATE INDEX idx_fee_status ON fee_payments(status);

-- Comments
COMMENT ON TABLE payment_transactions IS 'Stores all payment transactions across subscription, salary, and fee payments';
COMMENT ON TABLE subscriptions IS 'Stores school subscription plan details and history';
COMMENT ON TABLE salary_payments IS 'Stores employee salary payment records';
COMMENT ON TABLE fee_payments IS 'Stores student fee payment records with invoicing';

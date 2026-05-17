-- ================================================================
-- COMPLETE SETUP: Run this entire file in MySQL Workbench
-- File: Inventory-service-backend/database/WORKBENCH_SETUP.sql
-- 
-- Instructions:
--   1. Open MySQL Workbench
--   2. Connect to your local MySQL server
--   3. File -> Open SQL Script -> select this file
--   4. Click the lightning bolt (Execute All)
--   5. Refresh the Schemas panel -> you will see 'eduplus-inventory'
-- ================================================================

CREATE DATABASE IF NOT EXISTS `eduplus-inventory`
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `eduplus-inventory`;

SET FOREIGN_KEY_CHECKS = 0;
SET SQL_MODE = 'NO_AUTO_VALUE_ON_ZERO';


-- roles table
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    full_name VARCHAR(200) NOT NULL,
    phone VARCHAR(20),
    department VARCHAR(100),
    enabled BIT(1) NOT NULL DEFAULT 1,
    account_expired BIT(1) NOT NULL DEFAULT 0,
    account_locked BIT(1) NOT NULL DEFAULT 0,
    password_expired BIT(1) NOT NULL DEFAULT 0,
    deleted BIT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- user_roles join table
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SELECT 'Auth tables created' AS status;


-- categories table
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    name VARCHAR(150) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    parent_category_id BIGINT,
    active BIT(1) NOT NULL DEFAULT 1,
    deleted BIT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_cat_parent FOREIGN KEY (parent_category_id) REFERENCES categories(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- vendors table
CREATE TABLE IF NOT EXISTS vendors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    vendor_code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    contact_person VARCHAR(150),
    email VARCHAR(255),
    phone VARCHAR(20),
    alternate_phone VARCHAR(20),
    address VARCHAR(500),
    city VARCHAR(100),
    state VARCHAR(100),
    pincode VARCHAR(10),
    country VARCHAR(100) DEFAULT 'India',
    gst_number VARCHAR(20),
    pan_number VARCHAR(15),
    bank_name VARCHAR(150),
    bank_account_number VARCHAR(30),
    bank_ifsc_code VARCHAR(15),
    payment_terms VARCHAR(50),
    vendor_type VARCHAR(50),
    credit_limit DECIMAL(15,2),
    credit_days INT,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    notes TEXT,
    deleted BIT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- inventory_items table
CREATE TABLE IF NOT EXISTS inventory_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    item_code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    category_id BIGINT,
    unit VARCHAR(20) NOT NULL,
    item_type VARCHAR(50) NOT NULL,
    unit_price DECIMAL(15,2),
    reorder_level DECIMAL(15,2),
    reorder_quantity DECIMAL(15,2),
    minimum_stock DECIMAL(15,2),
    maximum_stock DECIMAL(15,2),
    location VARCHAR(100),
    hsn_code VARCHAR(20),
    gst_rate DECIMAL(5,2),
    brand VARCHAR(100),
    model VARCHAR(100),
    specifications TEXT,
    image_url VARCHAR(500),
    active BIT(1) NOT NULL DEFAULT 1,
    deleted BIT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_item_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SELECT 'Core master tables created' AS status;


-- stock_entries table (current stock levels per item)
CREATE TABLE IF NOT EXISTS stock_entries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    inventory_item_id BIGINT NOT NULL,
    location VARCHAR(100),
    current_quantity DECIMAL(15,2) NOT NULL DEFAULT 0,
    reserved_quantity DECIMAL(15,2) NOT NULL DEFAULT 0,
    available_quantity DECIMAL(15,2) NOT NULL DEFAULT 0,
    batch_number VARCHAR(50),
    expiry_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_se_item FOREIGN KEY (inventory_item_id) REFERENCES inventory_items(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- stock_transactions table (full audit trail of every stock movement)
CREATE TABLE IF NOT EXISTS stock_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    inventory_item_id BIGINT NOT NULL,
    transaction_type VARCHAR(50) NOT NULL,
    quantity DECIMAL(15,2) NOT NULL,
    previous_quantity DECIMAL(15,2),
    new_quantity DECIMAL(15,2),
    unit_price DECIMAL(15,2),
    total_value DECIMAL(15,2),
    reference_type VARCHAR(50),
    reference_id BIGINT,
    reference_number VARCHAR(100),
    from_location VARCHAR(100),
    to_location VARCHAR(100),
    remarks VARCHAR(500),
    batch_number VARCHAR(50),
    transaction_date DATETIME,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_st_item FOREIGN KEY (inventory_item_id) REFERENCES inventory_items(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SELECT 'Stock tables created' AS status;


-- purchase_requisitions table
CREATE TABLE IF NOT EXISTS purchase_requisitions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    requisition_number VARCHAR(50) NOT NULL UNIQUE,
    requisition_date DATETIME NOT NULL,
    required_date DATE,
    requested_by VARCHAR(150),
    department VARCHAR(100),
    priority VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    purpose VARCHAR(500),
    approved_by VARCHAR(150),
    approved_date DATETIME,
    rejection_reason VARCHAR(500),
    remarks TEXT,
    estimated_value DECIMAL(15,2) NOT NULL DEFAULT 0,
    deleted BIT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- purchase_requisition_items table
CREATE TABLE IF NOT EXISTS purchase_requisition_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    purchase_requisition_id BIGINT NOT NULL,
    inventory_item_id BIGINT NOT NULL,
    requested_quantity DECIMAL(15,2) NOT NULL,
    approved_quantity DECIMAL(15,2),
    estimated_unit_price DECIMAL(15,2),
    estimated_total_price DECIMAL(15,2),
    justification VARCHAR(500),
    remarks VARCHAR(500),
    CONSTRAINT fk_pri_pr FOREIGN KEY (purchase_requisition_id) REFERENCES purchase_requisitions(id) ON DELETE CASCADE,
    CONSTRAINT fk_pri_item FOREIGN KEY (inventory_item_id) REFERENCES inventory_items(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- quotations table
CREATE TABLE IF NOT EXISTS quotations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    quotation_number VARCHAR(50) NOT NULL UNIQUE,
    quotation_date DATETIME NOT NULL,
    valid_until DATE,
    vendor_id BIGINT NOT NULL,
    purchase_requisition_id BIGINT,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    subtotal DECIMAL(15,2) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    total_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    payment_terms VARCHAR(200),
    delivery_terms VARCHAR(200),
    remarks TEXT,
    approved_by VARCHAR(150),
    approved_date DATETIME,
    deleted BIT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_qt_vendor FOREIGN KEY (vendor_id) REFERENCES vendors(id),
    CONSTRAINT fk_qt_pr FOREIGN KEY (purchase_requisition_id) REFERENCES purchase_requisitions(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- quotation_items table
CREATE TABLE IF NOT EXISTS quotation_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    quotation_id BIGINT NOT NULL,
    inventory_item_id BIGINT NOT NULL,
    quantity DECIMAL(15,2) NOT NULL,
    unit_price DECIMAL(15,2) NOT NULL,
    discount_percent DECIMAL(5,2) NOT NULL DEFAULT 0,
    tax_percent DECIMAL(5,2) NOT NULL DEFAULT 0,
    total_price DECIMAL(15,2),
    delivery_days VARCHAR(50),
    remarks VARCHAR(500),
    CONSTRAINT fk_qi_quotation FOREIGN KEY (quotation_id) REFERENCES quotations(id) ON DELETE CASCADE,
    CONSTRAINT fk_qi_item FOREIGN KEY (inventory_item_id) REFERENCES inventory_items(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SELECT 'Requisition and Quotation tables created' AS status;


-- purchase_orders table
CREATE TABLE IF NOT EXISTS purchase_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    po_number VARCHAR(50) NOT NULL UNIQUE,
    po_date DATETIME NOT NULL,
    expected_delivery_date DATE,
    vendor_id BIGINT NOT NULL,
    purchase_requisition_id BIGINT,
    quotation_id BIGINT,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    subtotal DECIMAL(15,2) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    shipping_charges DECIMAL(15,2) NOT NULL DEFAULT 0,
    total_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    payment_terms VARCHAR(200),
    delivery_address VARCHAR(500),
    shipping_method VARCHAR(100),
    approved_by VARCHAR(150),
    approved_date DATETIME,
    remarks TEXT,
    cancel_reason VARCHAR(500),
    deleted BIT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_po_vendor FOREIGN KEY (vendor_id) REFERENCES vendors(id),
    CONSTRAINT fk_po_pr FOREIGN KEY (purchase_requisition_id) REFERENCES purchase_requisitions(id) ON DELETE SET NULL,
    CONSTRAINT fk_po_qt FOREIGN KEY (quotation_id) REFERENCES quotations(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- purchase_order_items table
CREATE TABLE IF NOT EXISTS purchase_order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    purchase_order_id BIGINT NOT NULL,
    inventory_item_id BIGINT NOT NULL,
    ordered_quantity DECIMAL(15,2) NOT NULL,
    received_quantity DECIMAL(15,2) NOT NULL DEFAULT 0,
    pending_quantity DECIMAL(15,2) NOT NULL DEFAULT 0,
    unit_price DECIMAL(15,2) NOT NULL,
    discount_percent DECIMAL(5,2) NOT NULL DEFAULT 0,
    tax_percent DECIMAL(5,2) NOT NULL DEFAULT 0,
    total_price DECIMAL(15,2),
    remarks VARCHAR(500),
    CONSTRAINT fk_poi_po FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_poi_item FOREIGN KEY (inventory_item_id) REFERENCES inventory_items(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SELECT 'Purchase Order tables created' AS status;


-- material_inwards table (goods receipt)
CREATE TABLE IF NOT EXISTS material_inwards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    inward_number VARCHAR(50) NOT NULL UNIQUE,
    inward_date DATETIME NOT NULL,
    vendor_id BIGINT NOT NULL,
    purchase_order_id BIGINT,
    delivery_note_number VARCHAR(100),
    vehicle_number VARCHAR(30),
    received_by VARCHAR(150),
    inspected_by VARCHAR(150),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    remarks TEXT,
    total_value DECIMAL(15,2) NOT NULL DEFAULT 0,
    deleted BIT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_mi_vendor FOREIGN KEY (vendor_id) REFERENCES vendors(id),
    CONSTRAINT fk_mi_po FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- material_inward_items table
CREATE TABLE IF NOT EXISTS material_inward_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    material_inward_id BIGINT NOT NULL,
    inventory_item_id BIGINT NOT NULL,
    ordered_quantity DECIMAL(15,2),
    received_quantity DECIMAL(15,2) NOT NULL,
    accepted_quantity DECIMAL(15,2),
    rejected_quantity DECIMAL(15,2) NOT NULL DEFAULT 0,
    unit_price DECIMAL(15,2),
    total_price DECIMAL(15,2),
    batch_number VARCHAR(50),
    expiry_date DATE,
    rejection_reason VARCHAR(500),
    remarks VARCHAR(500),
    CONSTRAINT fk_mii_inward FOREIGN KEY (material_inward_id) REFERENCES material_inwards(id) ON DELETE CASCADE,
    CONSTRAINT fk_mii_item FOREIGN KEY (inventory_item_id) REFERENCES inventory_items(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- invoices table
CREATE TABLE IF NOT EXISTS invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    invoice_number VARCHAR(50) NOT NULL UNIQUE,
    vendor_invoice_number VARCHAR(100),
    invoice_date DATETIME NOT NULL,
    due_date DATE,
    vendor_id BIGINT NOT NULL,
    purchase_order_id BIGINT,
    material_inward_id BIGINT,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    subtotal DECIMAL(15,2) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    total_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    paid_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    balance_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    payment_mode VARCHAR(50),
    payment_date DATETIME,
    payment_reference VARCHAR(100),
    approved_by VARCHAR(150),
    approved_date DATETIME,
    remarks TEXT,
    deleted BIT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_vendor FOREIGN KEY (vendor_id) REFERENCES vendors(id),
    CONSTRAINT fk_inv_po FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id) ON DELETE SET NULL,
    CONSTRAINT fk_inv_mi FOREIGN KEY (material_inward_id) REFERENCES material_inwards(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SELECT 'Material Inward and Invoice tables created' AS status;


-- bills table
CREATE TABLE IF NOT EXISTS bills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    bill_number VARCHAR(50) NOT NULL UNIQUE,
    bill_date DATETIME NOT NULL,
    due_date DATE,
    vendor_id BIGINT,
    invoice_id BIGINT,
    bill_type VARCHAR(30) NOT NULL DEFAULT 'VENDOR',
    status VARCHAR(30) NOT NULL DEFAULT 'UNPAID',
    amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    paid_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    balance_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    payment_mode VARCHAR(50),
    payment_date DATETIME,
    payment_reference VARCHAR(100),
    description VARCHAR(500),
    remarks TEXT,
    deleted BIT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_bill_vendor FOREIGN KEY (vendor_id) REFERENCES vendors(id) ON DELETE SET NULL,
    CONSTRAINT fk_bill_invoice FOREIGN KEY (invoice_id) REFERENCES invoices(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- budgets table
CREATE TABLE IF NOT EXISTS budgets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    budget_code VARCHAR(50) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    department VARCHAR(100),
    financial_year VARCHAR(10),
    budget_type VARCHAR(50),
    start_date DATE,
    end_date DATE,
    allocated_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    used_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    available_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    approved_by VARCHAR(150),
    approved_date DATETIME,
    remarks TEXT,
    deleted BIT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- budget_items table
CREATE TABLE IF NOT EXISTS budget_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    budget_id BIGINT NOT NULL,
    category_id BIGINT,
    description VARCHAR(500),
    allocated_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    used_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    available_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    remarks VARCHAR(500),
    CONSTRAINT fk_bi_budget FOREIGN KEY (budget_id) REFERENCES budgets(id) ON DELETE CASCADE,
    CONSTRAINT fk_bi_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SELECT 'Bills and Budget tables created' AS status;


-- advance_requests table
CREATE TABLE IF NOT EXISTS advance_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    request_number VARCHAR(50) NOT NULL UNIQUE,
    request_date DATETIME NOT NULL,
    vendor_id BIGINT,
    purchase_order_id BIGINT,
    requested_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    approved_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    paid_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    purpose VARCHAR(500),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    priority VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    approved_by VARCHAR(150),
    approved_date DATETIME,
    rejection_reason VARCHAR(500),
    payment_mode VARCHAR(50),
    payment_date DATETIME,
    payment_reference VARCHAR(100),
    remarks TEXT,
    deleted BIT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_ar_vendor FOREIGN KEY (vendor_id) REFERENCES vendors(id) ON DELETE SET NULL,
    CONSTRAINT fk_ar_po FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- material_maintenance table
CREATE TABLE IF NOT EXISTS material_maintenance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    maintenance_number VARCHAR(50) NOT NULL UNIQUE,
    maintenance_date DATETIME NOT NULL,
    next_maintenance_date DATE,
    inventory_item_id BIGINT NOT NULL,
    maintenance_type VARCHAR(50),
    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    performed_by VARCHAR(150),
    vendor_name VARCHAR(200),
    maintenance_cost DECIMAL(15,2) NOT NULL DEFAULT 0,
    description TEXT,
    work_done TEXT,
    parts_replaced VARCHAR(500),
    remarks TEXT,
    deleted BIT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_mm_item FOREIGN KEY (inventory_item_id) REFERENCES inventory_items(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- stock_verifications table
CREATE TABLE IF NOT EXISTS stock_verifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    verification_number VARCHAR(50) NOT NULL UNIQUE,
    verification_date DATETIME NOT NULL,
    verified_by VARCHAR(150),
    supervised_by VARCHAR(150),
    location VARCHAR(100),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    remarks TEXT,
    approved_by VARCHAR(150),
    approved_date DATETIME,
    deleted BIT(1) NOT NULL DEFAULT 0,
    deleted_at DATETIME,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- stock_verification_items table
CREATE TABLE IF NOT EXISTS stock_verification_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    stock_verification_id BIGINT NOT NULL,
    inventory_item_id BIGINT NOT NULL,
    system_quantity DECIMAL(15,2),
    physical_quantity DECIMAL(15,2),
    variance DECIMAL(15,2),
    variance_reason VARCHAR(500),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    remarks VARCHAR(500),
    CONSTRAINT fk_svi_sv FOREIGN KEY (stock_verification_id) REFERENCES stock_verifications(id) ON DELETE CASCADE,
    CONSTRAINT fk_svi_item FOREIGN KEY (inventory_item_id) REFERENCES inventory_items(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- notifications table
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(20) NOT NULL,
    module VARCHAR(50),
    reference_type VARCHAR(50),
    reference_id BIGINT,
    is_read BIT(1) NOT NULL DEFAULT 0,
    read_at DATETIME,
    priority VARCHAR(20) DEFAULT 'NORMAL',
    date_created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SELECT 'All remaining tables created successfully' AS status;


-- Performance indexes on frequently queried columns

-- users
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_deleted ON users(deleted);

-- categories
CREATE INDEX IF NOT EXISTS idx_categories_code ON categories(code);
CREATE INDEX IF NOT EXISTS idx_categories_deleted ON categories(deleted);

-- vendors
CREATE INDEX IF NOT EXISTS idx_vendors_code ON vendors(vendor_code);
CREATE INDEX IF NOT EXISTS idx_vendors_status ON vendors(status);
CREATE INDEX IF NOT EXISTS idx_vendors_deleted ON vendors(deleted);

-- inventory_items
CREATE INDEX IF NOT EXISTS idx_items_code ON inventory_items(item_code);
CREATE INDEX IF NOT EXISTS idx_items_category ON inventory_items(category_id);
CREATE INDEX IF NOT EXISTS idx_items_deleted ON inventory_items(deleted);
CREATE INDEX IF NOT EXISTS idx_items_active ON inventory_items(active);

-- stock_entries
CREATE INDEX IF NOT EXISTS idx_se_item ON stock_entries(inventory_item_id);
CREATE INDEX IF NOT EXISTS idx_se_location ON stock_entries(location);

-- stock_transactions
CREATE INDEX IF NOT EXISTS idx_st_item ON stock_transactions(inventory_item_id);
CREATE INDEX IF NOT EXISTS idx_st_type ON stock_transactions(transaction_type);
CREATE INDEX IF NOT EXISTS idx_st_date ON stock_transactions(date_created);
CREATE INDEX IF NOT EXISTS idx_st_ref ON stock_transactions(reference_number);

-- purchase_requisitions
CREATE INDEX IF NOT EXISTS idx_pr_number ON purchase_requisitions(requisition_number);
CREATE INDEX IF NOT EXISTS idx_pr_status ON purchase_requisitions(status);
CREATE INDEX IF NOT EXISTS idx_pr_deleted ON purchase_requisitions(deleted);

-- quotations
CREATE INDEX IF NOT EXISTS idx_qt_number ON quotations(quotation_number);
CREATE INDEX IF NOT EXISTS idx_qt_vendor ON quotations(vendor_id);
CREATE INDEX IF NOT EXISTS idx_qt_status ON quotations(status);

-- purchase_orders
CREATE INDEX IF NOT EXISTS idx_po_number ON purchase_orders(po_number);
CREATE INDEX IF NOT EXISTS idx_po_vendor ON purchase_orders(vendor_id);
CREATE INDEX IF NOT EXISTS idx_po_status ON purchase_orders(status);
CREATE INDEX IF NOT EXISTS idx_po_date ON purchase_orders(po_date);
CREATE INDEX IF NOT EXISTS idx_po_deleted ON purchase_orders(deleted);

-- material_inwards
CREATE INDEX IF NOT EXISTS idx_mi_number ON material_inwards(inward_number);
CREATE INDEX IF NOT EXISTS idx_mi_vendor ON material_inwards(vendor_id);
CREATE INDEX IF NOT EXISTS idx_mi_status ON material_inwards(status);

-- invoices
CREATE INDEX IF NOT EXISTS idx_inv_number ON invoices(invoice_number);
CREATE INDEX IF NOT EXISTS idx_inv_vendor ON invoices(vendor_id);
CREATE INDEX IF NOT EXISTS idx_inv_status ON invoices(status);

-- bills
CREATE INDEX IF NOT EXISTS idx_bill_number ON bills(bill_number);
CREATE INDEX IF NOT EXISTS idx_bill_status ON bills(status);

-- budgets
CREATE INDEX IF NOT EXISTS idx_budget_code ON budgets(budget_code);
CREATE INDEX IF NOT EXISTS idx_budget_dept ON budgets(department);
CREATE INDEX IF NOT EXISTS idx_budget_year ON budgets(financial_year);

-- advance_requests
CREATE INDEX IF NOT EXISTS idx_ar_number ON advance_requests(request_number);
CREATE INDEX IF NOT EXISTS idx_ar_status ON advance_requests(status);

-- material_maintenance
CREATE INDEX IF NOT EXISTS idx_mm_number ON material_maintenance(maintenance_number);
CREATE INDEX IF NOT EXISTS idx_mm_item ON material_maintenance(inventory_item_id);
CREATE INDEX IF NOT EXISTS idx_mm_next ON material_maintenance(next_maintenance_date);

-- stock_verifications
CREATE INDEX IF NOT EXISTS idx_sv_number ON stock_verifications(verification_number);
CREATE INDEX IF NOT EXISTS idx_sv_status ON stock_verifications(status);

-- notifications
CREATE INDEX IF NOT EXISTS idx_notif_user ON notifications(user_id);
CREATE INDEX IF NOT EXISTS idx_notif_read ON notifications(is_read);
CREATE INDEX IF NOT EXISTS idx_notif_date ON notifications(date_created);

SELECT 'All indexes created' AS status;


SET FOREIGN_KEY_CHECKS = 1;

-- ================================================================
-- Verify: show all created tables
-- ================================================================
SHOW TABLES;

SELECT 
    TABLE_NAME AS 'Table',
    TABLE_ROWS AS 'Rows',
    ENGINE AS 'Engine'
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'eduplus-inventory'
ORDER BY TABLE_NAME;

SELECT 'eduplus-inventory database setup complete!' AS Result;

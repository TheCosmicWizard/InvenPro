USE `eduplus-inventory`;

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

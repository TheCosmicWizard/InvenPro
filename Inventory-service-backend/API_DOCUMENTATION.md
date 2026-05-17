# Inventory Management System - API Documentation

**Base URL:** `http://localhost:8080`  
**API Prefix:** `/api`  
**Auth:** Bearer JWT token in `Authorization` header

---

## Authentication

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/auth/login` | Login and get JWT token | No |
| POST | `/api/auth/logout` | Logout (client discards token) | Yes |
| POST | `/api/auth/refresh` | Refresh JWT token | Yes |
| GET  | `/api/auth/me` | Get current user profile | Yes |
| POST | `/api/auth/change-password` | Change password | Yes |

### Login Request
```json
POST /api/auth/login
{
  "username": "admin",
  "password": "Admin@123"
}
```

### Login Response
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
    "expiresIn": 86400,
    "user": {
      "id": 1,
      "username": "admin",
      "fullName": "System Administrator",
      "roles": ["ROLE_ADMIN"]
    }
  }
}
```

---

## Standard Response Format

### Success
```json
{
  "success": true,
  "message": "Success",
  "data": { ... },
  "timestamp": 1700000000000
}
```

### Paginated
```json
{
  "success": true,
  "message": "Success",
  "data": [ ... ],
  "meta": {
    "total": 100,
    "page": 1,
    "pageSize": 10,
    "totalPages": 10,
    "hasNext": true,
    "hasPrev": false
  }
}
```

### Error
```json
{
  "success": false,
  "message": "Error description",
  "errors": [],
  "statusCode": 400
}
```

---

## Query Parameters (all list endpoints)

| Param | Type | Description |
|-------|------|-------------|
| `page` | int | Page number (default: 1) |
| `pageSize` | int | Items per page (default: 10, max: 100) |
| `search` | string | Search term |
| `sort` | string | Sort field |
| `order` | string | `asc` or `desc` |

---

## Users `/api/users`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users` | List users (`?search=`, `?status=active`) |
| POST | `/api/users` | Create user |
| GET | `/api/users/{id}` | Get user |
| PUT | `/api/users/{id}` | Update user |
| DELETE | `/api/users/{id}` | Soft delete user |

### Create User Body
```json
{
  "username": "john.doe",
  "password": "Pass@123",
  "email": "john@example.com",
  "fullName": "John Doe",
  "phone": "9876543210",
  "department": "Stores",
  "roles": ["ROLE_COORDINATOR"]
}
```

---

## Categories `/api/categories`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/categories` | List categories |
| GET | `/api/categories/tree` | Category hierarchy tree |
| POST | `/api/categories` | Create category |
| GET | `/api/categories/{id}` | Get category |
| PUT | `/api/categories/{id}` | Update category |
| DELETE | `/api/categories/{id}` | Delete category |

---

## Inventory Items `/api/inventory/items`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/inventory/items` | List items (`?categoryId=`, `?itemType=`, `?lowStock=true`) |
| GET | `/api/inventory/items/low-stock` | Get all low stock items |
| POST | `/api/inventory/items` | Create item |
| GET | `/api/inventory/items/{id}` | Get item |
| PUT | `/api/inventory/items/{id}` | Update item |
| DELETE | `/api/inventory/items/{id}` | Soft delete item |
| GET | `/api/inventory/items/{id}/stock` | Get item stock summary + transactions |

### Create Item Body
```json
{
  "name": "A4 Paper Ream",
  "categoryId": 3,
  "unit": "REAM",
  "itemType": "CONSUMABLE",
  "unitPrice": 250.00,
  "reorderLevel": 10,
  "reorderQuantity": 50,
  "hsnCode": "4802",
  "gstRate": 12
}
```

---

## Stock Management `/api/inventory/stocks`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/inventory/stocks` | List stock entries |
| POST | `/api/inventory/stocks/{id}/adjust` | Adjust stock (ADD/SUBTRACT/SET) |
| POST | `/api/inventory/stocks/transfer` | Transfer stock between locations |
| GET | `/api/inventory/stocks/transactions` | Stock transaction history |

### Adjust Stock Body
```json
{
  "transactionType": "ADD",
  "quantity": 50,
  "remarks": "Manual adjustment"
}
```

---

## Vendors `/api/vendors`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/vendors` | List vendors (`?status=ACTIVE`, `?vendorType=SUPPLIER`) |
| POST | `/api/vendors` | Create vendor |
| GET | `/api/vendors/{id}` | Get vendor |
| PUT | `/api/vendors/{id}` | Update vendor |
| DELETE | `/api/vendors/{id}` | Soft delete vendor |
| GET | `/api/vendors/{id}/stats` | Vendor statistics |

---

## Purchase Requisitions `/api/purchase/requisitions`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/purchase/requisitions` | List (`?status=SUBMITTED`, `?department=`) |
| POST | `/api/purchase/requisitions` | Create requisition |
| GET | `/api/purchase/requisitions/{id}` | Get with line items |
| DELETE | `/api/purchase/requisitions/{id}` | Delete (DRAFT/REJECTED only) |
| POST | `/api/purchase/requisitions/{id}/submit` | Submit for approval |
| POST | `/api/purchase/requisitions/{id}/approve` | Approve |
| POST | `/api/purchase/requisitions/{id}/reject` | Reject with reason |

---

## Quotations `/api/quotations`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/quotations` | List quotations |
| POST | `/api/quotations` | Create quotation |
| GET | `/api/quotations/{id}` | Get with line items |
| DELETE | `/api/quotations/{id}` | Delete |
| POST | `/api/quotations/{id}/approve` | Approve quotation |

---

## Purchase Orders `/api/purchase/orders`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/purchase/orders` | List POs (`?status=APPROVED`, `?vendorId=`) |
| POST | `/api/purchase/orders` | Create PO |
| GET | `/api/purchase/orders/{id}` | Get with line items |
| DELETE | `/api/purchase/orders/{id}` | Delete (DRAFT only) |
| POST | `/api/purchase/orders/{id}/status` | Update status |

### Status Transitions
`DRAFT → APPROVED → SENT → PARTIAL/RECEIVED → CLOSED`  
Any status → `CANCELLED`

---

## Material Inward `/api/material/inwards`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/material/inwards` | List inwards |
| POST | `/api/material/inwards` | Create inward entry |
| GET | `/api/material/inwards/{id}` | Get with items |
| DELETE | `/api/material/inwards/{id}` | Delete (non-accepted) |
| POST | `/api/material/inwards/{id}/accept` | Accept and update stock |

---

## Material Maintenance `/api/material/maintenance`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/material/maintenance` | List records |
| GET | `/api/material/maintenance/upcoming` | Upcoming maintenance (`?days=7`) |
| POST | `/api/material/maintenance` | Create record |
| GET | `/api/material/maintenance/{id}` | Get record |
| PUT | `/api/material/maintenance/{id}` | Update record |
| DELETE | `/api/material/maintenance/{id}` | Delete record |

---

## Stock Verification `/api/stock/verifications`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/stock/verifications` | List verifications |
| POST | `/api/stock/verifications` | Create (auto-populates items) |
| GET | `/api/stock/verifications/{id}` | Get with items |
| DELETE | `/api/stock/verifications/{id}` | Delete (PENDING only) |
| POST | `/api/stock/verifications/{id}/counts` | Record physical counts |
| POST | `/api/stock/verifications/{id}/complete` | Mark as completed |
| POST | `/api/stock/verifications/{id}/approve` | Approve and apply adjustments |

---

## Invoices `/api/invoices`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/invoices` | List invoices |
| POST | `/api/invoices` | Create invoice |
| GET | `/api/invoices/{id}` | Get invoice |
| DELETE | `/api/invoices/{id}` | Delete (non-paid) |
| POST | `/api/invoices/{id}/approve` | Approve invoice |
| POST | `/api/invoices/{id}/payment` | Record payment |

---

## Bills `/api/bills`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/bills` | List bills |
| POST | `/api/bills` | Create bill |
| GET | `/api/bills/{id}` | Get bill |
| DELETE | `/api/bills/{id}` | Delete (non-paid) |
| POST | `/api/bills/{id}/payment` | Record payment |

---

## Budget `/api/budgets`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/budgets` | List (`?financialYear=2025-26`, `?department=`) |
| POST | `/api/budgets` | Create budget |
| GET | `/api/budgets/{id}` | Get with items |
| PUT | `/api/budgets/{id}` | Update budget |
| DELETE | `/api/budgets/{id}` | Delete budget |

---

## Advance Requests `/api/advance-requests`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/advance-requests` | List requests |
| POST | `/api/advance-requests` | Create request |
| GET | `/api/advance-requests/{id}` | Get request |
| DELETE | `/api/advance-requests/{id}` | Delete (PENDING/REJECTED) |
| POST | `/api/advance-requests/{id}/approve` | Approve |
| POST | `/api/advance-requests/{id}/reject` | Reject |
| POST | `/api/advance-requests/{id}/payment` | Record payment |

---

## Dashboard `/api/dashboard`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/dashboard/stats` | Summary KPIs |
| GET | `/api/dashboard/low-stock-alerts` | Low stock items |
| GET | `/api/dashboard/recent-transactions` | Recent stock movements (`?limit=10`) |
| GET | `/api/dashboard/monthly-trend` | Monthly purchase trend (`?months=6`) |
| GET | `/api/dashboard/category-stock` | Category-wise stock value |
| GET | `/api/dashboard/procurement-summary` | Procurement overview |

---

## Reports `/api/reports`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/reports/stock` | Stock report (`?categoryId=`, `?lowStockOnly=true`) |
| GET | `/api/reports/purchase-orders` | PO report (`?fromDate=`, `?toDate=`, `?status=`) |
| GET | `/api/reports/vendors` | Vendor performance report |
| GET | `/api/reports/transactions` | Transaction report (`?fromDate=`, `?toDate=`, `?transactionType=`) |
| GET | `/api/reports/budget` | Budget utilization report (`?financialYear=`, `?department=`) |

---

## Notifications `/api/notifications`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/notifications` | List (`?unreadOnly=true`) |
| POST | `/api/notifications/{id}/read` | Mark as read |
| POST | `/api/notifications/read-all` | Mark all as read |
| DELETE | `/api/notifications/{id}` | Delete notification |

---

## Default Credentials

| Username | Password | Role |
|----------|----------|------|
| `admin` | `Admin@123` | ROLE_ADMIN |
| `coordinator` | `Coord@123` | ROLE_COORDINATOR |

---

## Roles & Permissions

| Role | Description |
|------|-------------|
| `ROLE_ADMIN` | Full system access |
| `ROLE_COORDINATOR` | Inventory operations |
| `ROLE_VIEWER` | Read-only access |

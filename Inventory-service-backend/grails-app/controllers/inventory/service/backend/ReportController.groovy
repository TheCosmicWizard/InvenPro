package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * ReportController - report generation endpoints
 *
 * GET /api/reports/stock
 * GET /api/reports/purchase-orders
 * GET /api/reports/vendors
 * GET /api/reports/transactions
 * GET /api/reports/budget
 */
class ReportController extends BaseApiController {

    ReportService reportService

    static allowedMethods = [
        stock         : 'GET',
        purchaseOrders: 'GET',
        vendors       : 'GET',
        transactions  : 'GET',
        budget        : 'GET'
    ]

    def stock() {
        try {
            renderOk(reportService.getStockReport(params))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def purchaseOrders() {
        try {
            renderOk(reportService.getPurchaseOrderReport(params))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def vendors() {
        try {
            renderOk(reportService.getVendorReport(params))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def transactions() {
        try {
            renderOk(reportService.getTransactionReport(params))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def budget() {
        try {
            renderOk(reportService.getBudgetReport(params))
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}

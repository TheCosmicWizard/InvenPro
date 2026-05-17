package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * DashboardController - analytics and summary data for the home dashboard
 *
 * GET /api/dashboard/stats
 * GET /api/dashboard/low-stock-alerts
 * GET /api/dashboard/recent-transactions
 * GET /api/dashboard/monthly-trend
 * GET /api/dashboard/category-stock
 * GET /api/dashboard/procurement-summary
 */
class DashboardController extends BaseApiController {

    DashboardService dashboardService

    static allowedMethods = [
        stats              : 'GET',
        lowStockAlerts     : 'GET',
        recentTransactions : 'GET',
        monthlyTrend       : 'GET',
        categoryStock      : 'GET',
        procurementSummary : 'GET'
    ]

    def stats() {
        try {
            renderOk(dashboardService.getStats())
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def lowStockAlerts() {
        try {
            renderOk(dashboardService.getLowStockAlerts())
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def recentTransactions() {
        try {
            int limit = (params.limit ?: 10) as int
            renderOk(dashboardService.getRecentTransactions(limit))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def monthlyTrend() {
        try {
            int months = (params.months ?: 6) as int
            renderOk(dashboardService.getMonthlyPurchaseTrend(months))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def categoryStock() {
        try {
            renderOk(dashboardService.getCategoryWiseStock())
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def procurementSummary() {
        try {
            renderOk(dashboardService.getProcurementSummary())
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}

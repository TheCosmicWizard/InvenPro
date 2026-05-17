package inventory.service.backend

import inventory.service.backend.controller.BaseApiController

/**
 * StockController - stock management, adjustments, transfers, and transactions
 *
 * GET    /api/inventory/stocks
 * POST   /api/inventory/stocks/{id}/adjust
 * POST   /api/inventory/stocks/transfer
 * GET    /api/inventory/stocks/transactions
 */
class StockController extends BaseApiController {

    StockService stockService

    static allowedMethods = [
        index       : 'GET',
        adjust      : 'POST',
        transfer    : 'POST',
        transactions: 'GET'
    ]

    def index() {
        try {
            Map result = stockService.getStockList(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def adjust(Long id) {
        try {
            Map body = getRequestBody()
            body.updatedBy = getCurrentUsername()
            renderOk(stockService.adjustStock(id, body), 'Stock adjusted successfully')
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def transfer() {
        try {
            Map body = getRequestBody()
            body.createdBy = getCurrentUsername()
            renderOk(stockService.transferStock(body))
        } catch (Exception e) {
            renderError(e.message)
        }
    }

    def transactions() {
        try {
            Map result = stockService.getTransactions(params)
            renderPaginated(result.data as List, result.total as long, result.page as int, result.pageSize as int)
        } catch (Exception e) {
            renderError(e.message)
        }
    }
}

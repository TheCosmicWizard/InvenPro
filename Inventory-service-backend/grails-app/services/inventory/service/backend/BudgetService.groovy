package inventory.service.backend

import grails.gorm.transactions.Transactional
import inventory.service.backend.util.NumberGenerator

import java.text.SimpleDateFormat

/**
 * BudgetService - departmental budget management
 */
@Transactional
class BudgetService {

    NumberGenerator numberGenerator

    Map list(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 10) as int
        String search = params.search ?: ''
        String status = params.status ?: ''
        String department = params.department ?: ''
        String financialYear = params.financialYear ?: ''

        def criteria = Budget.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            eq('deleted', false)
            if (search) {
                or {
                    ilike('budgetCode', "%${search}%")
                    ilike('title', "%${search}%")
                    ilike('department', "%${search}%")
                }
            }
            if (status) eq('status', status.toUpperCase())
            if (department) ilike('department', "%${department}%")
            if (financialYear) eq('financialYear', financialYear)
            order('dateCreated', 'desc')
        }

        long total = Budget.countByDeleted(false)
        [data: results.collect { toMap(it) }, total: total, page: page, pageSize: pageSize]
    }

    Map get(Long id) {
        Budget budget = Budget.get(id)
        if (!budget || budget.deleted) throw new RuntimeException('Budget not found')
        toDetailMap(budget)
    }

    Map create(Map data) {
        BigDecimal allocated = data.allocatedAmount as BigDecimal ?: 0
        Budget budget = new Budget(
            budgetCode      : numberGenerator.generateBudgetCode(),
            title           : data.title,
            department      : data.department,
            financialYear   : data.financialYear,
            budgetType      : data.budgetType ?: 'ANNUAL',
            startDate       : parseDate(data.startDate as String),
            endDate         : parseDate(data.endDate as String),
            allocatedAmount : allocated,
            usedAmount      : 0,
            availableAmount : allocated,
            status          : 'ACTIVE',
            remarks         : data.remarks,
            createdBy       : data.createdBy
        )
        budget.save(failOnError: true)

        (data.items as List<Map>)?.each { itemData ->
            BigDecimal itemAllocated = itemData.allocatedAmount as BigDecimal ?: 0
            new BudgetItem(
                budget         : budget,
                category       : itemData.categoryId ? Category.get(itemData.categoryId as Long) : null,
                description    : itemData.description,
                allocatedAmount: itemAllocated,
                usedAmount     : 0,
                availableAmount: itemAllocated,
                remarks        : itemData.remarks
            ).save(failOnError: true)
        }

        toDetailMap(budget)
    }

    Map update(Long id, Map data) {
        Budget budget = Budget.get(id)
        if (!budget || budget.deleted) throw new RuntimeException('Budget not found')

        budget.title         = data.title ?: budget.title
        budget.department    = data.department ?: budget.department
        budget.financialYear = data.financialYear ?: budget.financialYear
        budget.budgetType    = data.budgetType ?: budget.budgetType
        budget.status        = data.status ?: budget.status
        budget.remarks       = data.remarks ?: budget.remarks
        budget.updatedBy     = data.updatedBy

        if (data.allocatedAmount != null) {
            budget.allocatedAmount = data.allocatedAmount as BigDecimal
            budget.availableAmount = budget.allocatedAmount - budget.usedAmount
        }

        budget.save(failOnError: true)
        toMap(budget)
    }

    void delete(Long id) {
        Budget budget = Budget.get(id)
        if (!budget || budget.deleted) throw new RuntimeException('Budget not found')
        budget.deleted = true
        budget.deletedAt = new Date()
        budget.save(failOnError: true)
    }

    private Date parseDate(String dateStr) {
        if (!dateStr) return null
        try { return new SimpleDateFormat('yyyy-MM-dd').parse(dateStr) } catch (Exception e) { return null }
    }

    private Map toMap(Budget budget) {
        [
            id             : budget.id,
            budgetCode     : budget.budgetCode,
            title          : budget.title,
            department     : budget.department,
            financialYear  : budget.financialYear,
            budgetType     : budget.budgetType,
            startDate      : budget.startDate,
            endDate        : budget.endDate,
            allocatedAmount: budget.allocatedAmount,
            usedAmount     : budget.usedAmount,
            availableAmount: budget.availableAmount,
            status         : budget.status,
            approvedBy     : budget.approvedBy,
            approvedDate   : budget.approvedDate,
            dateCreated    : budget.dateCreated
        ]
    }

    private Map toDetailMap(Budget budget) {
        List<Map> items = BudgetItem.findAllByBudget(budget).collect { item ->
            [
                id             : item.id,
                categoryId     : item.category?.id,
                categoryName   : item.category?.name,
                description    : item.description,
                allocatedAmount: item.allocatedAmount,
                usedAmount     : item.usedAmount,
                availableAmount: item.availableAmount,
                remarks        : item.remarks
            ]
        }
        toMap(budget) + [remarks: budget.remarks, items: items]
    }
}

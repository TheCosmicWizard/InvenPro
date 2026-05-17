package inventory.service.backend

/**
 * BudgetItem - category-wise budget line items
 */
class BudgetItem {

    Budget budget
    Category category
    String description
    BigDecimal allocatedAmount = 0
    BigDecimal usedAmount = 0
    BigDecimal availableAmount = 0
    String remarks

    static belongsTo = [budget: Budget]

    static constraints = {
        category nullable: true
        description nullable: true, maxSize: 500
        allocatedAmount min: 0.0
        usedAmount min: 0.0
        availableAmount min: 0.0
        remarks nullable: true, maxSize: 500
    }

    static mapping = {
        table 'budget_items'
    }
}

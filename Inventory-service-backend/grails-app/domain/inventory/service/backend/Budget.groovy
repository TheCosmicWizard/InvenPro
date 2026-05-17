package inventory.service.backend

/**
 * Budget domain - departmental budget management
 */
class Budget {

    String budgetCode
    String title
    String department
    String financialYear    // e.g. 2025-26
    String budgetType       // ANNUAL, QUARTERLY, MONTHLY, PROJECT
    Date startDate
    Date endDate
    BigDecimal allocatedAmount = 0
    BigDecimal usedAmount = 0
    BigDecimal availableAmount = 0
    String status = 'ACTIVE'  // DRAFT, ACTIVE, EXHAUSTED, CLOSED
    String approvedBy
    Date approvedDate
    String remarks

    // Audit
    Date dateCreated
    Date lastUpdated
    String createdBy
    String updatedBy
    boolean deleted = false
    Date deletedAt

    static hasMany = [budgetItems: BudgetItem]

    static constraints = {
        budgetCode blank: false, unique: true, maxSize: 50
        title blank: false, maxSize: 200
        department nullable: true, maxSize: 100
        financialYear nullable: true, maxSize: 10
        budgetType nullable: true, maxSize: 50
        startDate nullable: true
        endDate nullable: true
        allocatedAmount min: 0.0
        usedAmount min: 0.0
        availableAmount min: 0.0
        approvedBy nullable: true, maxSize: 150
        approvedDate nullable: true
        remarks nullable: true, maxSize: 1000
        createdBy nullable: true, maxSize: 100
        updatedBy nullable: true, maxSize: 100
        deletedAt nullable: true
    }

    static mapping = {
        table 'budgets'
    }

    @Override
    String toString() { "$budgetCode - $title" }
}

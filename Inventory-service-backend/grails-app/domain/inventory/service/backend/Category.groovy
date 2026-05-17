package inventory.service.backend

/**
 * Category domain - product/inventory item categories (supports hierarchy)
 */
class Category {

    String name
    String code
    String description
    Category parentCategory   // nullable — top-level categories have no parent
    boolean active = true

    // Audit
    Date dateCreated
    Date lastUpdated
    String createdBy
    String updatedBy
    boolean deleted = false
    Date deletedAt

    // Self-referential: do NOT use belongsTo for the parent — it causes cascade delete issues
    static hasMany = [subCategories: Category]

    static constraints = {
        name           blank: false, maxSize: 150
        code           blank: false, unique: true, maxSize: 50, matches: '[A-Z0-9_-]+'
        description    nullable: true, maxSize: 500
        parentCategory nullable: true
        createdBy      nullable: true, maxSize: 100
        updatedBy      nullable: true, maxSize: 100
        deletedAt      nullable: true
    }

    static mapping = {
        table 'categories'
        parentCategory column: 'parent_category_id'
    }

    @Override
    String toString() { name }
}

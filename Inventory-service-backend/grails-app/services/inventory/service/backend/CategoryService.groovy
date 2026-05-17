package inventory.service.backend

import grails.gorm.transactions.Transactional

/**
 * CategoryService - inventory category management
 */
@Transactional
class CategoryService {

    Map list(Map params) {
        int page = (params.page ?: 1) as int
        int pageSize = (params.pageSize ?: 50) as int
        String search = params.search ?: ''
        boolean activeOnly = params.activeOnly != 'false'

        def criteria = Category.createCriteria()
        def results = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            eq('deleted', false)
            if (activeOnly) eq('active', true)
            if (search) {
                or {
                    ilike('name', "%${search}%")
                    ilike('code', "%${search}%")
                }
            }
            order('name', 'asc')
        }

        long total = Category.countByDeleted(false)
        [data: results.collect { toMap(it) }, total: total, page: page, pageSize: pageSize]
    }

    List<Map> getTree() {
        List<Category> roots = Category.findAllByDeletedAndParentCategoryIsNull(false)
        roots.collect { buildTree(it) }
    }

    Map get(Long id) {
        Category cat = Category.get(id)
        if (!cat || cat.deleted) throw new RuntimeException('Category not found')
        toMap(cat)
    }

    Map create(Map data) {
        if (Category.findByCode(data.code as String)) {
            throw new RuntimeException("Category code '${data.code}' already exists")
        }
        Category cat = new Category(
            name          : data.name,
            code          : (data.code as String)?.toUpperCase(),
            description   : data.description,
            parentCategory: data.parentId ? Category.get(data.parentId as Long) : null,
            active        : data.active != null ? data.active as boolean : true,
            createdBy     : data.createdBy
        )
        cat.save(failOnError: true)
        toMap(cat)
    }

    Map update(Long id, Map data) {
        Category cat = Category.get(id)
        if (!cat || cat.deleted) throw new RuntimeException('Category not found')

        cat.name           = data.name ?: cat.name
        cat.description    = data.description ?: cat.description
        cat.parentCategory = data.parentId ? Category.get(data.parentId as Long) : cat.parentCategory
        cat.active         = data.active != null ? data.active as boolean : cat.active
        cat.updatedBy      = data.updatedBy
        cat.save(failOnError: true)
        toMap(cat)
    }

    void delete(Long id) {
        Category cat = Category.get(id)
        if (!cat || cat.deleted) throw new RuntimeException('Category not found')
        long itemCount = InventoryItem.countByCategoryAndDeleted(cat, false)
        if (itemCount > 0) throw new RuntimeException("Cannot delete category with ${itemCount} active items")
        cat.deleted = true
        cat.deletedAt = new Date()
        cat.save(failOnError: true)
    }

    private Map buildTree(Category cat) {
        [
            id      : cat.id,
            name    : cat.name,
            code    : cat.code,
            active  : cat.active,
            children: cat.subCategories?.findAll { !it.deleted }?.collect { buildTree(it) } ?: []
        ]
    }

    private Map toMap(Category cat) {
        [
            id          : cat.id,
            name        : cat.name,
            code        : cat.code,
            description : cat.description,
            parentId    : cat.parentCategory?.id,
            parentName  : cat.parentCategory?.name,
            active      : cat.active,
            itemCount   : InventoryItem.countByCategoryAndDeleted(cat, false),
            dateCreated : cat.dateCreated,
            lastUpdated : cat.lastUpdated
        ]
    }
}

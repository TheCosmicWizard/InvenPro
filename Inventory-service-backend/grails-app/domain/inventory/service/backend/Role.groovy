package inventory.service.backend

/**
 * Role domain - defines system roles for RBAC
 */
class Role {

    String name        // ROLE_ADMIN, ROLE_COORDINATOR, ROLE_VIEWER
    String description

    static hasMany = [userRoles: UserRole]

    static constraints = {
        name blank: false, unique: true, maxSize: 50
        description nullable: true, maxSize: 255
    }

    static mapping = {
        table 'roles'
    }

    @Override
    String toString() { name }
}

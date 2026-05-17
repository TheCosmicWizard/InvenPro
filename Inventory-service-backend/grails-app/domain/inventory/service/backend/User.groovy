package inventory.service.backend

/**
 * User domain - system users with authentication support
 */
class User {

    String username
    String password
    String email
    String fullName
    String phone
    String department
    boolean enabled = true
    boolean accountExpired = false
    boolean accountLocked = false
    boolean passwordExpired = false

    // Audit fields
    Date dateCreated
    Date lastUpdated
    String createdBy
    String updatedBy

    // Soft delete
    boolean deleted = false
    Date deletedAt

    static hasMany = [userRoles: UserRole]

    static constraints = {
        username blank: false, unique: true, maxSize: 100
        password blank: false, maxSize: 255
        email blank: false, unique: true, email: true, maxSize: 255
        fullName blank: false, maxSize: 200
        phone nullable: true, maxSize: 20
        department nullable: true, maxSize: 100
        createdBy nullable: true, maxSize: 100
        updatedBy nullable: true, maxSize: 100
        deletedAt nullable: true
    }

    static mapping = {
        table 'users'
        password column: 'password_hash'
    }

    Set<Role> getAuthorities() {
        UserRole.findAllByUser(this)*.role as Set
    }

    @Override
    String toString() { username }
}

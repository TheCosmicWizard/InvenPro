package inventory.service.backend

/**
 * Join table for User <-> Role many-to-many.
 * Composite-id classes MUST implement Serializable (Hibernate requirement).
 */
class UserRole implements Serializable {

    private static final long serialVersionUID = 1L

    User user
    Role role

    static constraints = {
        user unique: 'role'
    }

    static mapping = {
        table 'user_roles'
        id composite: ['user', 'role']
        version false
    }

    @Override
    boolean equals(Object other) {
        if (other instanceof UserRole) {
            return other.user?.id == user?.id && other.role?.id == role?.id
        }
        false
    }

    @Override
    int hashCode() {
        int result = user ? user.id.hashCode() : 0
        result = 31 * result + (role ? role.id.hashCode() : 0)
        result
    }
}

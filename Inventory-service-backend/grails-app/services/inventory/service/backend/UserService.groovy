package inventory.service.backend

import grails.gorm.transactions.Transactional
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

/**
 * UserService - CRUD and management for system users.
 * BCryptPasswordEncoder is Spring-injected via resources.groovy (not new'd).
 */
@Transactional
class UserService {

    // Spring-injected — declared in resources.groovy
    BCryptPasswordEncoder passwordEncoder

    Map list(Map params) {
        int page     = (params.page     ?: 1)  as int
        int pageSize = (params.pageSize ?: 10) as int
        String search = params.search ?: ''
        String status = params.status ?: ''

        def criteria = User.createCriteria()
        def results  = criteria.list(max: pageSize, offset: (page - 1) * pageSize) {
            eq('deleted', false)
            if (search) {
                or {
                    ilike('username',   "%${search}%")
                    ilike('fullName',   "%${search}%")
                    ilike('email',      "%${search}%")
                    ilike('department', "%${search}%")
                }
            }
            if (status == 'active')   eq('enabled', true)
            if (status == 'inactive') eq('enabled', false)
            order(params.sort ?: 'fullName', params.order ?: 'asc')
        }

        long total = User.createCriteria().count {
            eq('deleted', false)
            if (search) {
                or {
                    ilike('username', "%${search}%")
                    ilike('fullName', "%${search}%")
                    ilike('email',    "%${search}%")
                }
            }
        }

        [data: results.collect { toMap(it) }, total: total, page: page, pageSize: pageSize]
    }

    Map get(Long id) {
        User user = User.get(id)
        if (!user || user.deleted) throw new RuntimeException('User not found')
        toMap(user)
    }

    Map create(Map data) {
        if (!data.username) throw new RuntimeException('Username is required')
        if (!data.email)    throw new RuntimeException('Email is required')

        if (User.findByUsername(data.username as String)) {
            throw new RuntimeException("Username '${data.username}' already exists")
        }
        if (User.findByEmail(data.email as String)) {
            throw new RuntimeException("Email '${data.email}' already exists")
        }

        User user = new User(
            username  : data.username,
            password  : passwordEncoder.encode(data.password as String ?: 'Password@123'),
            email     : data.email,
            fullName  : data.fullName ?: data.username,
            phone     : data.phone,
            department: data.department,
            enabled   : data.enabled != null ? data.enabled as boolean : true,
            createdBy : data.createdBy
        )
        user.save(failOnError: true)

        List<String> roleNames = data.roles as List<String> ?: ['ROLE_VIEWER']
        roleNames.each { roleName ->
            Role role = Role.findByName(roleName)
            if (role) new UserRole(user: user, role: role).save(failOnError: true)
        }

        toMap(user)
    }

    Map update(Long id, Map data) {
        User user = User.get(id)
        if (!user || user.deleted) throw new RuntimeException('User not found')

        user.fullName   = data.fullName   ?: user.fullName
        user.email      = data.email      ?: user.email
        user.phone      = data.phone      ?: user.phone
        user.department = data.department ?: user.department
        user.enabled    = data.enabled    != null ? data.enabled as boolean : user.enabled
        user.updatedBy  = data.updatedBy

        if (data.password) {
            user.password = passwordEncoder.encode(data.password as String)
        }

        if (data.roles) {
            UserRole.findAllByUser(user)*.delete()
            (data.roles as List<String>).each { roleName ->
                Role role = Role.findByName(roleName)
                if (role) new UserRole(user: user, role: role).save(failOnError: true)
            }
        }

        user.save(failOnError: true)
        toMap(user)
    }

    void delete(Long id) {
        User user = User.get(id)
        if (!user || user.deleted) throw new RuntimeException('User not found')
        user.deleted   = true
        user.deletedAt = new Date()
        user.save(failOnError: true)
    }

    private Map toMap(User user) {
        [
            id         : user.id,
            username   : user.username,
            email      : user.email,
            fullName   : user.fullName,
            phone      : user.phone,
            department : user.department,
            enabled    : user.enabled,
            roles      : user.getAuthorities()*.name,
            dateCreated: user.dateCreated,
            lastUpdated: user.lastUpdated
        ]
    }
}

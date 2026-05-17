package inventory.service.backend

import groovy.util.logging.Slf4j
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

/**
 * BootStrap — seeds initial roles, users, categories, and a sample vendor.
 * Runs once on startup; all operations are idempotent (findOrCreate pattern).
 */
@Slf4j
class BootStrap {

    // Spring-injected — declared in resources.groovy
    BCryptPasswordEncoder passwordEncoder

    def init = { servletContext ->
        Role.withTransaction {
            // ── Roles ──────────────────────────────────────────────────────
            Role adminRole = Role.findByName('ROLE_ADMIN') ?: new Role(
                name       : 'ROLE_ADMIN',
                description: 'System Administrator - full access'
            ).save(failOnError: true, flush: true)

            Role managerRole = Role.findByName('ROLE_MANAGER') ?: new Role(
                name       : 'ROLE_MANAGER',
                description: 'Inventory Manager - manage inventory operations'
            ).save(failOnError: true, flush: true)

            Role purchaseRole = Role.findByName('ROLE_PURCHASE') ?: new Role(
                name       : 'ROLE_PURCHASE',
                description: 'Purchase Officer - manage procurement'
            ).save(failOnError: true, flush: true)

            Role financeRole = Role.findByName('ROLE_FINANCE') ?: new Role(
                name       : 'ROLE_FINANCE',
                description: 'Finance Officer - manage budgets and payments'
            ).save(failOnError: true, flush: true)

            Role warehouseRole = Role.findByName('ROLE_WAREHOUSE') ?: new Role(
                name       : 'ROLE_WAREHOUSE',
                description: 'Warehouse Staff - stock operations'
            ).save(failOnError: true, flush: true)

            Role.findByName('ROLE_VIEWER') ?: new Role(
                name       : 'ROLE_VIEWER',
                description: 'Viewer - read-only access'
            ).save(failOnError: true, flush: true)

            // Keep legacy coordinator role for backward compatibility
            Role.findByName('ROLE_COORDINATOR') ?: new Role(
                name       : 'ROLE_COORDINATOR',
                description: 'Inventory Coordinator - manage inventory operations'
            ).save(failOnError: true, flush: true)

            // ── Admin User ──────────────────────────────────────────────────
            if (!User.findByUsername('admin')) {
                User admin = new User(
                    username  : 'admin',
                    password  : passwordEncoder.encode('Admin@123'),
                    email     : 'admin@inventory.com',
                    fullName  : 'System Administrator',
                    department: 'IT',
                    enabled   : true
                ).save(failOnError: true, flush: true)
                new UserRole(user: admin, role: adminRole).save(failOnError: true, flush: true)
                log.info 'Created admin user (admin / Admin@123)'
            }

            // ── Coordinator User ────────────────────────────────────────────
            if (!User.findByUsername('coordinator')) {
                Role coordRole = Role.findByName('ROLE_COORDINATOR')
                User coordinator = new User(
                    username  : 'coordinator',
                    password  : passwordEncoder.encode('Coord@123'),
                    email     : 'coordinator@inventory.com',
                    fullName  : 'Inventory Coordinator',
                    department: 'Stores',
                    enabled   : true
                ).save(failOnError: true, flush: true)
                if (coordRole) new UserRole(user: coordinator, role: coordRole).save(failOnError: true, flush: true)
                log.info 'Created coordinator user (coordinator / Coord@123)'
            }

            // ── Sample Categories ───────────────────────────────────────────
            [
                [code: 'ELEC',  name: 'Electronics',         desc: 'Electronic components and devices'   ],
                [code: 'FURN',  name: 'Furniture',            desc: 'Office and lab furniture'            ],
                [code: 'STAT',  name: 'Stationery',           desc: 'Office stationery and supplies'      ],
                [code: 'CHEM',  name: 'Chemicals',            desc: 'Laboratory chemicals and reagents'   ],
                [code: 'MECH',  name: 'Mechanical',           desc: 'Mechanical parts and tools'          ],
                [code: 'COMP',  name: 'Computer Peripherals', desc: 'Computers and accessories'           ],
                [code: 'SAFE',  name: 'Safety Equipment',     desc: 'Safety and protective equipment'     ],
                [code: 'CLEAN', name: 'Cleaning Supplies',    desc: 'Housekeeping and cleaning materials' ],
            ].each { catData ->
                if (!Category.findByCode(catData.code as String)) {
                    new Category(
                        name       : catData.name,
                        code       : catData.code,
                        description: catData.desc,
                        active     : true,
                        createdBy  : 'system'
                    ).save(failOnError: true, flush: true)
                }
            }

            // ── Sample Vendor ───────────────────────────────────────────────
            if (!Vendor.findByVendorCode('VND-SAMPLE-001')) {
                new Vendor(
                    vendorCode   : 'VND-SAMPLE-001',
                    name         : 'ABC Supplies Pvt Ltd',
                    contactPerson: 'Rajesh Kumar',
                    email        : 'rajesh@abcsupplies.com',
                    phone        : '9876543210',
                    address      : '123 Industrial Area',
                    city         : 'Mumbai',
                    state        : 'Maharashtra',
                    pincode      : '400001',
                    gstNumber    : '27AABCA1234A1Z5',
                    vendorType   : 'SUPPLIER',
                    status       : 'ACTIVE',
                    paymentTerms : 'NET30',
                    createdBy    : 'system'
                ).save(failOnError: true, flush: true)
                log.info 'Created sample vendor'
            }
        }

        log.info 'BootStrap complete.'
    }

    def destroy = {}
}

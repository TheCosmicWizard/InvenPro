<script setup>
import { ref, onMounted } from 'vue'
import { Shield, Plus, Edit2, Trash2, Key, RefreshCw } from 'lucide-vue-next'
import PageHeader   from '@/components/ui/PageHeader.vue'
import DataTable    from '@/components/ui/DataTable.vue'
import StatusBadge  from '@/components/ui/StatusBadge.vue'
import AppModal     from '@/components/ui/AppModal.vue'
import LoadingState from '@/components/ui/LoadingState.vue'
import PaginationBar from '@/components/ui/PaginationBar.vue'
import { userService } from '@/services/inventory.service.js'
import { usePaginatedApi, useApi } from '@/composables/useApi.js'

const { items: users, loading, error, pagination, fetch, nextPage, prevPage } =
  usePaginatedApi(userService.list)

const { loading: saving, call: callSave } = useApi()

const showModal    = ref(false)
const showPwdModal = ref(false)
const activeTab    = ref('users')
const saveError    = ref('')
const editUser     = ref(null)
const pwdUser      = ref(null)

const form = ref({
  username: '', email: '', fullName: '', password: '',
  role: 'ROLE_VIEWER', department: '',
})
const pwdForm = ref({ newPassword: '', confirmPassword: '' })

const departments = ['IT', 'Operations', 'Procurement', 'Warehouse', 'Finance', 'Management']
const roleOptions = [
  { value: 'ROLE_ADMIN',     label: 'Super Admin'       },
  { value: 'ROLE_MANAGER',   label: 'Inventory Manager' },
  { value: 'ROLE_PURCHASE',  label: 'Purchase Officer'  },
  { value: 'ROLE_FINANCE',   label: 'Finance Officer'   },
  { value: 'ROLE_WAREHOUSE', label: 'Warehouse Staff'   },
  { value: 'ROLE_VIEWER',    label: 'Viewer'            },
]

const roles = [
  { name: 'Super Admin',       users: 0, color: 'from-red-500 to-red-600',     permissions: ['All Modules', 'User Management', 'System Settings', 'Reports'] },
  { name: 'Inventory Manager', users: 0, color: 'from-indigo-500 to-indigo-600',permissions: ['Inventory', 'Stock', 'Material Inward', 'Reports'] },
  { name: 'Purchase Officer',  users: 0, color: 'from-amber-500 to-amber-600', permissions: ['Purchase Orders', 'Vendors', 'Quotations', 'Requisitions'] },
  { name: 'Finance Officer',   users: 0, color: 'from-emerald-500 to-emerald-600',permissions: ['Budget', 'Invoice', 'Bills', 'Reports'] },
  { name: 'Warehouse Staff',   users: 0, color: 'from-violet-500 to-violet-600',permissions: ['Stock Management', 'Material Inward', 'Stock Verification'] },
  { name: 'Viewer',            users: 0, color: 'from-slate-500 to-slate-600', permissions: ['Dashboard', 'Reports (Read Only)'] },
]

const userColumns = [
  { key: 'id',         label: 'User ID',    sortable: true },
  { key: 'fullName',   label: 'Name',       sortable: true },
  { key: 'email',      label: 'Email'                      },
  { key: 'roles',      label: 'Role',       sortable: true },
  { key: 'department', label: 'Department', sortable: true },
  { key: 'enabled',    label: 'Status',     sortable: true },
  { key: 'actions',    label: 'Actions'                    },
]

async function loadData() {
  await fetch()
  // Update role user counts
  roles.forEach(r => {
    r.users = users.value.filter(u =>
      u.roles?.some(role => role.replace('ROLE_', '').toLowerCase() === r.name.toLowerCase().replace(' ', '_'))
    ).length
  })
}

function openAdd() {
  editUser.value = null
  form.value = { username: '', email: '', fullName: '', password: '', role: 'ROLE_VIEWER', department: '' }
  saveError.value = ''
  showModal.value = true
}

function openEdit(row) {
  editUser.value = row
  form.value = {
    username:   row.username,
    email:      row.email,
    fullName:   row.fullName   || '',
    password:   '',
    role:       row.roles?.[0] || 'ROLE_VIEWER',
    department: row.department || '',
  }
  saveError.value = ''
  showModal.value = true
}

function openChangePassword(row) {
  pwdUser.value  = row
  pwdForm.value  = { newPassword: '', confirmPassword: '' }
  saveError.value = ''
  showPwdModal.value = true
}

async function saveUser() {
  if (!editUser.value && !form.value.username) { saveError.value = 'Username is required'; return }
  if (!form.value.email)    { saveError.value = 'Email is required'; return }
  if (!editUser.value && !form.value.password) { saveError.value = 'Password is required for new users'; return }

  saveError.value = ''
  try {
    const payload = {
      username:   form.value.username,
      email:      form.value.email,
      fullName:   form.value.fullName,
      department: form.value.department,
      roles:      [form.value.role],
      enabled:    true,
    }
    if (form.value.password) payload.password = form.value.password

    if (editUser.value) {
      await callSave(userService.update, editUser.value.id, payload)
    } else {
      await callSave(userService.create, payload)
    }
    showModal.value = false
    await loadData()
  } catch (err) {
    saveError.value = err.message || 'Failed to save user'
  }
}

async function deleteUser(row) {
  if (!confirm(`Delete user "${row.fullName || row.username}"? This cannot be undone.`)) return
  try {
    await userService.delete(row.id)
    await loadData()
  } catch (err) {
    alert(err.message || 'Failed to delete user')
  }
}

async function savePassword() {
  if (!pwdForm.value.newPassword) { saveError.value = 'New password is required'; return }
  if (pwdForm.value.newPassword.length < 8) { saveError.value = 'Password must be at least 8 characters'; return }
  if (pwdForm.value.newPassword !== pwdForm.value.confirmPassword) { saveError.value = 'Passwords do not match'; return }

  saveError.value = ''
  try {
    await callSave(userService.update, pwdUser.value.id, { password: pwdForm.value.newPassword })
    showPwdModal.value = false
  } catch (err) {
    saveError.value = err.message || 'Failed to update password'
  }
}

function getRoleLabel(roles) {
  if (!roles?.length) return 'Viewer'
  return roles[0].replace('ROLE_', '').replace('_', ' ')
}

onMounted(loadData)
</script>

<template>
  <div class="space-y-6">
    <PageHeader
      title="User & Role Management"
      subtitle="Manage system users, assign roles, and control access permissions"
      :icon="Shield"
      icon-bg="from-violet-500 to-violet-600"
    >
      <button @click="loadData" class="p-2 text-slate-500 hover:text-violet-600 hover:bg-violet-50 rounded-xl transition-colors">
        <RefreshCw class="w-4 h-4" :class="{ 'animate-spin': loading }" />
      </button>
      <button
        @click="openAdd"
        class="flex items-center gap-2 px-4 py-2 bg-gradient-to-r from-violet-600 to-violet-500 text-white rounded-xl text-sm font-medium hover:from-violet-700 hover:to-violet-600 transition-all shadow-lg shadow-violet-200"
      >
        <Plus class="w-4 h-4" /> Add User
      </button>
    </PageHeader>

    <!-- Tabs -->
    <div class="flex gap-1 bg-slate-100 p-1 rounded-xl w-fit">
      <button
        v-for="tab in ['users', 'roles']"
        :key="tab"
        :class="[
          'px-5 py-2 rounded-lg text-sm font-medium capitalize transition-all',
          activeTab === tab ? 'bg-white text-slate-800 shadow-sm' : 'text-slate-500 hover:text-slate-700',
        ]"
        @click="activeTab = tab"
      >
        {{ tab === 'users' ? 'Users' : 'Roles & Permissions' }}
      </button>
    </div>

    <LoadingState :loading="loading" :error="error" label="Loading users..." @retry="loadData" />

    <!-- Users table -->
    <DataTable v-if="activeTab === 'users' && !loading && !error" :columns="userColumns" :rows="users" :page-size="pagination.pageSize">
      <template #header>
        <h3 class="font-semibold text-slate-800">System Users ({{ pagination.total }})</h3>
      </template>

      <template #cell-fullName="{ value, row }">
        <div class="flex items-center gap-2">
          <div class="w-7 h-7 rounded-full bg-gradient-to-br from-indigo-400 to-purple-500 flex items-center justify-center text-white text-xs font-bold shrink-0">
            {{ (value || row.username || '?').split(' ').map(w => w[0]).join('').slice(0, 2).toUpperCase() }}
          </div>
          <span class="font-medium text-slate-800">{{ value || row.username }}</span>
        </div>
      </template>

      <template #cell-roles="{ value }">
        <span class="px-2 py-0.5 bg-indigo-50 text-indigo-700 rounded-full text-xs font-medium">
          {{ getRoleLabel(value) }}
        </span>
      </template>

      <template #cell-enabled="{ value }">
        <StatusBadge :status="value ? 'active' : 'inactive'" />
      </template>

      <template #cell-actions="{ row }">
        <div class="flex items-center gap-1">
          <button
            @click="openEdit(row)"
            class="p-1.5 text-slate-400 hover:text-indigo-600 hover:bg-indigo-50 rounded-lg transition-colors"
            title="Edit user"
          >
            <Edit2 class="w-3.5 h-3.5" />
          </button>
          <button
            @click="openChangePassword(row)"
            class="p-1.5 text-slate-400 hover:text-amber-600 hover:bg-amber-50 rounded-lg transition-colors"
            title="Change password"
          >
            <Key class="w-3.5 h-3.5" />
          </button>
          <button
            @click="deleteUser(row)"
            class="p-1.5 text-slate-400 hover:text-red-600 hover:bg-red-50 rounded-lg transition-colors"
            title="Delete user"
          >
            <Trash2 class="w-3.5 h-3.5" />
          </button>
        </div>
      </template>
    </DataTable>

    <PaginationBar v-if="activeTab === 'users'" :pagination="pagination" :loading="loading" @prev="prevPage" @next="nextPage" />

    <!-- Roles grid -->
    <div v-if="activeTab === 'roles' && !loading" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
      <div
        v-for="role in roles"
        :key="role.name"
        class="bg-white rounded-2xl p-5 shadow-sm border border-slate-100"
      >
        <div class="flex items-start justify-between mb-4">
          <div :class="['w-10 h-10 rounded-xl bg-gradient-to-br flex items-center justify-center', role.color]">
            <Shield class="w-5 h-5 text-white" />
          </div>
          <span class="text-xs bg-slate-100 text-slate-600 px-2 py-1 rounded-full font-medium">
            {{ role.users }} users
          </span>
        </div>
        <h3 class="font-semibold text-slate-800 mb-3">{{ role.name }}</h3>
        <div class="space-y-1.5">
          <p class="text-xs font-medium text-slate-500 uppercase tracking-wider mb-2">Permissions</p>
          <div class="flex flex-wrap gap-1.5">
            <span
              v-for="perm in role.permissions"
              :key="perm"
              class="text-xs bg-slate-50 text-slate-600 border border-slate-200 px-2 py-0.5 rounded-lg"
            >
              {{ perm }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- Add/Edit User Modal -->
    <AppModal :show="showModal" :title="editUser ? 'Edit User' : 'Add New User'" size="lg" @close="showModal = false">
      <div v-if="saveError" class="mb-4 p-3 bg-red-50 border border-red-200 rounded-xl text-sm text-red-700">{{ saveError }}</div>
      <div class="grid grid-cols-2 gap-4">
        <div class="col-span-2">
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Full Name</label>
          <input v-model="form.fullName" type="text" placeholder="Enter full name" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all" />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Username {{ editUser ? '' : '*' }}</label>
          <input v-model="form.username" type="text" :disabled="!!editUser" placeholder="username" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all disabled:bg-slate-50 disabled:text-slate-400" />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Email *</label>
          <input v-model="form.email" type="email" placeholder="user@company.com" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all" />
        </div>
        <div v-if="!editUser">
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Password *</label>
          <input v-model="form.password" type="password" placeholder="Min 8 characters" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all" />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Role</label>
          <select v-model="form.role" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 bg-white transition-all">
            <option v-for="r in roleOptions" :key="r.value" :value="r.value">{{ r.label }}</option>
          </select>
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Department</label>
          <select v-model="form.department" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 bg-white transition-all">
            <option value="">Select department</option>
            <option v-for="d in departments" :key="d">{{ d }}</option>
          </select>
        </div>
      </div>
      <template #footer>
        <button @click="showModal = false" class="px-4 py-2 text-sm font-medium text-slate-700 bg-slate-100 rounded-xl hover:bg-slate-200 transition-colors">Cancel</button>
        <button
          @click="saveUser"
          :disabled="saving"
          class="px-5 py-2 text-sm font-medium text-white bg-gradient-to-r from-violet-600 to-violet-500 rounded-xl hover:from-violet-700 hover:to-violet-600 transition-all shadow-lg shadow-violet-200 disabled:opacity-60 flex items-center gap-2"
        >
          <svg v-if="saving" class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8z"/>
          </svg>
          {{ editUser ? 'Update User' : 'Create User' }}
        </button>
      </template>
    </AppModal>

    <!-- Change Password Modal -->
    <AppModal :show="showPwdModal" title="Change Password" @close="showPwdModal = false">
      <div v-if="saveError" class="mb-4 p-3 bg-red-50 border border-red-200 rounded-xl text-sm text-red-700">{{ saveError }}</div>
      <p class="text-sm text-slate-500 mb-4">Changing password for: <strong>{{ pwdUser?.fullName || pwdUser?.username }}</strong></p>
      <div class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">New Password *</label>
          <input v-model="pwdForm.newPassword" type="password" placeholder="Min 8 characters" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all" />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1.5">Confirm Password *</label>
          <input v-model="pwdForm.confirmPassword" type="password" placeholder="Repeat password" class="w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all" />
        </div>
      </div>
      <template #footer>
        <button @click="showPwdModal = false" class="px-4 py-2 text-sm font-medium text-slate-700 bg-slate-100 rounded-xl hover:bg-slate-200 transition-colors">Cancel</button>
        <button
          @click="savePassword"
          :disabled="saving"
          class="px-5 py-2 text-sm font-medium text-white bg-gradient-to-r from-amber-500 to-amber-600 rounded-xl hover:from-amber-600 hover:to-amber-700 transition-all shadow-lg shadow-amber-200 disabled:opacity-60"
        >
          Update Password
        </button>
      </template>
    </AppModal>
  </div>
</template>

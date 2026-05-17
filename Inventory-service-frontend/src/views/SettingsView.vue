<script setup>
import { ref } from 'vue'
import { Settings, Building2, Bell, Shield, Database, Save } from 'lucide-vue-next'
import PageHeader from '@/components/ui/PageHeader.vue'

const activeSection = ref('general')

const sections = [
  { key: 'general',       label: 'General',        icon: Settings  },
  { key: 'company',       label: 'Company',         icon: Building2 },
  { key: 'notifications', label: 'Notifications',   icon: Bell      },
  { key: 'security',      label: 'Security',        icon: Shield    },
  { key: 'backup',        label: 'Backup & Data',   icon: Database  },
]

const general = ref({
  systemName : 'InvenPro',
  timezone   : 'Asia/Kolkata',
  currency   : 'INR',
  dateFormat : 'DD/MM/YYYY',
  language   : 'English',
  fiscalYear : 'April - March',
})

const company = ref({
  name   : '',
  address: '',
  city   : '',
  state  : '',
  pincode: '',
  gst    : '',
  phone  : '',
  email  : '',
})

const notifications = ref({
  lowStock      : true,
  orderApproval : true,
  deliveryAlert : true,
  invoiceOverdue: true,
  emailNotif    : true,
  smsNotif      : false,
  browserNotif  : true,
})

const security = ref({
  twoFactor      : false,
  sessionTimeout : '30',
  passwordExpiry : '90',
  loginAttempts  : '5',
})

const saved    = ref(false)
const saving   = ref(false)

async function save() {
  saving.value = true
  // Settings are local-only for now — persist to localStorage
  try {
    localStorage.setItem('app_settings', JSON.stringify({
      general:       general.value,
      company:       company.value,
      notifications: notifications.value,
      security:      security.value,
    }))
    saved.value = true
    setTimeout(() => (saved.value = false), 2000)
  } finally {
    saving.value = false
  }
}

// Load saved settings on mount
const stored = localStorage.getItem('app_settings')
if (stored) {
  try {
    const parsed = JSON.parse(stored)
    if (parsed.general)       Object.assign(general.value,       parsed.general)
    if (parsed.company)       Object.assign(company.value,       parsed.company)
    if (parsed.notifications) Object.assign(notifications.value, parsed.notifications)
    if (parsed.security)      Object.assign(security.value,      parsed.security)
  } catch {}
}

const inputClass = 'w-full px-3 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:border-indigo-400 focus:ring-2 focus:ring-indigo-100 transition-all'
const selectClass = inputClass + ' bg-white'
</script>

<template>
  <div class="space-y-6">
    <PageHeader
      title="Settings"
      subtitle="Configure system preferences, company details, and security settings"
      :icon="Settings"
      icon-bg="from-slate-600 to-slate-700"
    >
      <button
        :class="[
          'flex items-center gap-2 px-4 py-2 rounded-xl text-sm font-medium transition-all shadow-lg',
          saved
            ? 'bg-emerald-500 text-white shadow-emerald-200'
            : 'bg-gradient-to-r from-indigo-600 to-indigo-500 text-white shadow-indigo-200 hover:from-indigo-700 hover:to-indigo-600',
        ]"
        @click="save"
        :disabled="saving"
      >
        <Save class="w-4 h-4" />
        {{ saved ? 'Saved!' : 'Save Changes' }}
      </button>
    </PageHeader>

    <div class="flex gap-6">
      <!-- Sidebar nav -->
      <div class="w-52 shrink-0">
        <div class="bg-white rounded-2xl shadow-sm border border-slate-100 p-2 space-y-1">
          <button
            v-for="s in sections"
            :key="s.key"
            :class="[
              'w-full flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium transition-all text-left',
              activeSection === s.key
                ? 'bg-gradient-to-r from-indigo-600 to-indigo-500 text-white shadow-md'
                : 'text-slate-600 hover:bg-slate-50',
            ]"
            @click="activeSection = s.key"
          >
            <component :is="s.icon" class="w-4 h-4 shrink-0" />
            {{ s.label }}
          </button>
        </div>
      </div>

      <!-- Content panels -->
      <div class="flex-1">

        <!-- General -->
        <div v-if="activeSection === 'general'" class="bg-white rounded-2xl p-6 shadow-sm border border-slate-100">
          <h2 class="text-lg font-semibold text-slate-800 mb-5">General Settings</h2>
          <div class="grid grid-cols-2 gap-5">
            <div>
              <label class="block text-sm font-medium text-slate-700 mb-1.5">System Name</label>
              <input v-model="general.systemName" type="text" :class="inputClass" />
            </div>
            <div>
              <label class="block text-sm font-medium text-slate-700 mb-1.5">Timezone</label>
              <select v-model="general.timezone" :class="selectClass">
                <option>Asia/Kolkata</option>
                <option>UTC</option>
                <option>America/New_York</option>
                <option>Europe/London</option>
              </select>
            </div>
            <div>
              <label class="block text-sm font-medium text-slate-700 mb-1.5">Currency</label>
              <select v-model="general.currency" :class="selectClass">
                <option>INR</option>
                <option>USD</option>
                <option>EUR</option>
                <option>GBP</option>
              </select>
            </div>
            <div>
              <label class="block text-sm font-medium text-slate-700 mb-1.5">Date Format</label>
              <select v-model="general.dateFormat" :class="selectClass">
                <option>DD/MM/YYYY</option>
                <option>MM/DD/YYYY</option>
                <option>YYYY-MM-DD</option>
              </select>
            </div>
            <div>
              <label class="block text-sm font-medium text-slate-700 mb-1.5">Language</label>
              <select v-model="general.language" :class="selectClass">
                <option>English</option>
                <option>Hindi</option>
              </select>
            </div>
            <div>
              <label class="block text-sm font-medium text-slate-700 mb-1.5">Fiscal Year</label>
              <select v-model="general.fiscalYear" :class="selectClass">
                <option>April - March</option>
                <option>January - December</option>
              </select>
            </div>
          </div>
        </div>

        <!-- Company -->
        <div v-if="activeSection === 'company'" class="bg-white rounded-2xl p-6 shadow-sm border border-slate-100">
          <h2 class="text-lg font-semibold text-slate-800 mb-5">Company Information</h2>
          <div class="grid grid-cols-2 gap-5">
            <div class="col-span-2">
              <label class="block text-sm font-medium text-slate-700 mb-1.5">Company Name</label>
              <input v-model="company.name" type="text" placeholder="Your company name" :class="inputClass" />
            </div>
            <div class="col-span-2">
              <label class="block text-sm font-medium text-slate-700 mb-1.5">Address</label>
              <input v-model="company.address" type="text" placeholder="Street address" :class="inputClass" />
            </div>
            <div>
              <label class="block text-sm font-medium text-slate-700 mb-1.5">City</label>
              <input v-model="company.city" type="text" placeholder="City" :class="inputClass" />
            </div>
            <div>
              <label class="block text-sm font-medium text-slate-700 mb-1.5">State</label>
              <input v-model="company.state" type="text" placeholder="State" :class="inputClass" />
            </div>
            <div>
              <label class="block text-sm font-medium text-slate-700 mb-1.5">GST Number</label>
              <input v-model="company.gst" type="text" placeholder="GST registration number" :class="inputClass" />
            </div>
            <div>
              <label class="block text-sm font-medium text-slate-700 mb-1.5">Phone</label>
              <input v-model="company.phone" type="tel" placeholder="+91 XXXXX XXXXX" :class="inputClass" />
            </div>
            <div class="col-span-2">
              <label class="block text-sm font-medium text-slate-700 mb-1.5">Email</label>
              <input v-model="company.email" type="email" placeholder="info@company.com" :class="inputClass" />
            </div>
          </div>
        </div>

        <!-- Notifications -->
        <div v-if="activeSection === 'notifications'" class="bg-white rounded-2xl p-6 shadow-sm border border-slate-100">
          <h2 class="text-lg font-semibold text-slate-800 mb-5">Notification Preferences</h2>
          <div class="space-y-1">
            <p class="text-sm font-medium text-slate-500 uppercase tracking-wider mb-3">Alert Types</p>
            <div
              v-for="(val, key) in notifications"
              :key="key"
              class="flex items-center justify-between py-3 border-b border-slate-100 last:border-0"
            >
              <p class="text-sm font-medium text-slate-700 capitalize">
                {{ key.replace(/([A-Z])/g, ' $1').trim() }}
              </p>
              <button
                :class="[
                  'relative w-11 h-6 rounded-full transition-colors duration-200',
                  notifications[key] ? 'bg-indigo-600' : 'bg-slate-200',
                ]"
                @click="notifications[key] = !notifications[key]"
              >
                <span
                  :class="[
                    'absolute top-0.5 left-0.5 w-5 h-5 bg-white rounded-full shadow transition-transform duration-200',
                    notifications[key] ? 'translate-x-5' : 'translate-x-0',
                  ]"
                />
              </button>
            </div>
          </div>
        </div>

        <!-- Security -->
        <div v-if="activeSection === 'security'" class="bg-white rounded-2xl p-6 shadow-sm border border-slate-100">
          <h2 class="text-lg font-semibold text-slate-800 mb-5">Security Settings</h2>
          <div class="space-y-5">
            <div class="flex items-center justify-between py-3 border-b border-slate-100">
              <div>
                <p class="text-sm font-medium text-slate-700">Two-Factor Authentication</p>
                <p class="text-xs text-slate-500 mt-0.5">Add an extra layer of security to your account</p>
              </div>
              <button
                :class="['relative w-11 h-6 rounded-full transition-colors duration-200', security.twoFactor ? 'bg-indigo-600' : 'bg-slate-200']"
                @click="security.twoFactor = !security.twoFactor"
              >
                <span :class="['absolute top-0.5 left-0.5 w-5 h-5 bg-white rounded-full shadow transition-transform duration-200', security.twoFactor ? 'translate-x-5' : 'translate-x-0']" />
              </button>
            </div>
            <div class="grid grid-cols-2 gap-5">
              <div>
                <label class="block text-sm font-medium text-slate-700 mb-1.5">Session Timeout (minutes)</label>
                <input v-model="security.sessionTimeout" type="number" min="5" :class="inputClass" />
              </div>
              <div>
                <label class="block text-sm font-medium text-slate-700 mb-1.5">Password Expiry (days)</label>
                <input v-model="security.passwordExpiry" type="number" min="0" :class="inputClass" />
              </div>
              <div>
                <label class="block text-sm font-medium text-slate-700 mb-1.5">Max Login Attempts</label>
                <input v-model="security.loginAttempts" type="number" min="3" max="10" :class="inputClass" />
              </div>
            </div>
          </div>
        </div>

        <!-- Backup -->
        <div v-if="activeSection === 'backup'" class="bg-white rounded-2xl p-6 shadow-sm border border-slate-100">
          <h2 class="text-lg font-semibold text-slate-800 mb-5">Backup & Data Management</h2>
          <div class="space-y-4">
            <div class="p-4 bg-emerald-50 border border-emerald-200 rounded-xl flex items-center gap-3">
              <div class="w-8 h-8 rounded-lg bg-emerald-100 flex items-center justify-center">
                <Database class="w-4 h-4 text-emerald-600" />
              </div>
              <div>
                <p class="text-sm font-medium text-emerald-800">Database connected</p>
                <p class="text-xs text-emerald-600">MySQL — eduplus-inventory</p>
              </div>
            </div>
            <div class="grid grid-cols-2 gap-3">
              <button class="p-4 border-2 border-dashed border-slate-200 rounded-xl text-sm font-medium text-slate-600 hover:border-indigo-300 hover:text-indigo-600 transition-all">
                Export All Data (CSV)
              </button>
              <button class="p-4 border-2 border-dashed border-slate-200 rounded-xl text-sm font-medium text-slate-600 hover:border-indigo-300 hover:text-indigo-600 transition-all">
                Import Data
              </button>
            </div>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

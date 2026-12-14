<script setup>
import { computed, onMounted, ref } from 'vue'
import { api, getCurrentUser, setCurrentUser } from './api.js'
import LoginPanel from './components/LoginPanel.vue'
import CaseList from './components/CaseList.vue'
import AuditPanel from './components/AuditPanel.vue'
import AdminPanel from './components/AdminPanel.vue'

const me = ref(null)
const cases = ref([])
const audit = ref([])
const catalog = ref({})
const claims = ref([])
const tab = ref('cases')
const error = ref('')

const has = (permission) => me.value?.permissions.includes(permission)

// Menus are derived from permissions, never from role names: if the
// backend reorganizes roles, this UI keeps working.
const tabs = computed(() => {
  const list = []
  if (has('POLICY_VIEW')) list.push({ id: 'cases', label: 'Policy cases' })
  if (has('CLAIM_VIEW')) list.push({ id: 'claims', label: 'Claims' })
  if (has('AUDIT_VIEW')) list.push({ id: 'audit', label: 'Decision audit' })
  if (has('ADMIN_MANAGE')) list.push({ id: 'admin', label: 'Role catalog' })
  return list
})

async function load() {
  error.value = ''
  me.value = await api.me()
  if (has('POLICY_VIEW')) cases.value = await api.cases()
  if (has('AUDIT_VIEW')) audit.value = await api.audit()
  if (has('ADMIN_MANAGE')) catalog.value = await api.roles()
  if (has('CLAIM_VIEW')) claims.value = await api.claims()
  if (!tabs.value.some((t) => t.id === tab.value)) {
    tab.value = tabs.value[0]?.id || 'cases'
  }
}

async function login(userId) {
  setCurrentUser(userId)
  try {
    await load()
  } catch (e) {
    error.value = e.message
    setCurrentUser(null)
    me.value = null
  }
}

function logout() {
  setCurrentUser(null)
  me.value = null
  cases.value = []
  audit.value = []
}

onMounted(() => {
  if (getCurrentUser()) login(getCurrentUser())
})
</script>

<template>
  <LoginPanel v-if="!me" @login="login" />

  <div v-else class="shell">
    <header>
      <div>
        <strong>{{ me.userId }}</strong>
        <span class="muted"> · branch {{ me.branch }}</span>
        <span class="chips">
          <span v-for="r in me.roles" :key="r" class="chip role">{{ r }}</span>
        </span>
      </div>
      <button class="ghost" @click="logout">Switch user</button>
    </header>

    <nav>
      <button
        v-for="t in tabs"
        :key="t.id"
        :class="{ active: tab === t.id }"
        @click="tab = t.id"
      >
        {{ t.label }}
      </button>
    </nav>

    <p v-if="error" class="error">{{ error }}</p>

    <main>
      <CaseList
        v-if="tab === 'cases'"
        :cases="cases"
        :can-create="has('POLICY_CREATE')"
        :branch="me.branch"
        @changed="load"
        @error="error = $event"
      />
      <section v-else-if="tab === 'claims'">
        <p class="muted">Claims workspace. Policy cases are not in your scope.</p>
        <table>
          <thead><tr><th>Claim</th><th>Type</th><th>Status</th></tr></thead>
          <tbody>
            <tr v-for="c in claims" :key="c.id">
              <td>{{ c.id }}</td><td>{{ c.type }}</td><td>{{ c.status }}</td>
            </tr>
          </tbody>
        </table>
      </section>
      <AuditPanel v-else-if="tab === 'audit'" :entries="audit" />
      <AdminPanel v-else-if="tab === 'admin'" :catalog="catalog" />
    </main>

    <footer class="muted">
      Permissions: {{ me.permissions.join(', ') || 'none' }}
    </footer>
  </div>
</template>

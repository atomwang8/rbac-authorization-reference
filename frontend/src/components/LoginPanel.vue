<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../api.js'

const emit = defineEmits(['login'])
const users = ref([])
const error = ref('')

onMounted(async () => {
  try {
    users.value = await api.demoUsers()
  } catch (e) {
    error.value = 'Cannot reach the backend. Is Spring Boot running on :8080?'
  }
})
</script>

<template>
  <section class="login">
    <h1>RBAC Authorization Reference</h1>
    <p class="muted">
      Simulated IdP login. Pick an identity — the groups shown are what a
      SAML assertion would carry. What you see next is decided by the
      backend mapping those groups to roles and permissions.
    </p>
    <p v-if="error" class="error">{{ error }}</p>
    <div class="user-grid">
      <button
        v-for="user in users"
        :key="user.userId"
        class="user-card"
        @click="emit('login', user.userId)"
      >
        <strong>{{ user.displayName }}</strong>
        <span class="muted">{{ user.userId }} · branch {{ user.branch }}</span>
        <span class="chips">
          <span v-for="g in user.groups" :key="g" class="chip">{{ g }}</span>
        </span>
      </button>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { api } from '../api.js'

const props = defineProps({
  cases: { type: Array, required: true },
  canCreate: { type: Boolean, default: false },
  branch: { type: String, default: '' },
})
const emit = defineEmits(['changed', 'error'])

const amount = ref(500000)
const decision = ref(null)

const fmt = (n) => new Intl.NumberFormat('en-US').format(n)

async function act(id, action) {
  try {
    await api.caseAction(id, action)
    decision.value = null
    emit('changed')
  } catch (e) {
    emit('error', e.message)
  }
}

async function create() {
  try {
    await api.createCase(props.branch, amount.value)
    emit('changed')
  } catch (e) {
    emit('error', e.message)
  }
}

async function why(id) {
  try {
    decision.value = { id, ...(await api.decision(id, 'POLICY_APPROVE')) }
  } catch (e) {
    emit('error', e.message)
  }
}
</script>

<template>
  <section>
    <form v-if="canCreate" class="create-form" @submit.prevent="create">
      <label>
        New case amount (branch {{ branch }})
        <input v-model.number="amount" type="number" min="1" step="10000" />
      </label>
      <button type="submit">Create draft</button>
    </form>

    <p v-if="cases.length === 0" class="muted">
      No cases in your scope. The backend filtered this list — it is not
      the frontend hiding rows.
    </p>
    <table v-else>
      <thead>
        <tr>
          <th>Case</th><th>Owner</th><th>Branch</th><th>Amount</th>
          <th>Status</th><th>Submitted by</th><th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="c in cases" :key="c.id">
          <td>{{ c.id }}</td>
          <td>{{ c.ownerAgentId }}</td>
          <td>{{ c.branch }}</td>
          <td>
            {{ fmt(c.amount) }}
            <span v-if="c.amount > 1000000" class="badge">high value</span>
          </td>
          <td><span class="pill" :data-status="c.status">{{ c.status }}</span></td>
          <td>{{ c.submittedBy || '—' }}</td>
          <td class="actions">
            <button
              v-if="c.allowedActions.POLICY_SUBMIT"
              @click="act(c.id, 'submit')"
            >Submit</button>
            <button
              v-if="c.allowedActions.POLICY_APPROVE"
              @click="act(c.id, 'approve')"
            >Approve</button>
            <button
              v-if="c.allowedActions.POLICY_REJECT"
              @click="act(c.id, 'reject')"
            >Reject</button>
            <button class="ghost" @click="why(c.id)">Why?</button>
          </td>
        </tr>
      </tbody>
    </table>

    <div v-if="decision" class="decision">
      <strong>{{ decision.id }} · POLICY_APPROVE:</strong>
      {{ decision.allowed ? 'allowed' : 'denied' }}
      <ul v-if="decision.reasons.length">
        <li v-for="r in decision.reasons" :key="r">{{ r }}</li>
      </ul>
    </div>
  </section>
</template>

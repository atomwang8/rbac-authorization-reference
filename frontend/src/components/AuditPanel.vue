<script setup>
defineProps({ entries: { type: Array, required: true } })
</script>

<template>
  <section>
    <p class="muted">
      Every authorization decision the backend made, allows and denials.
      Repeated denials are either a training problem or probing — either
      way they should be visible.
    </p>
    <p v-if="entries.length === 0" class="muted">No decisions recorded yet.</p>
    <table v-else>
      <thead>
        <tr><th>Time</th><th>User</th><th>Permission</th><th>Resource</th><th>Result</th><th>Reasons</th></tr>
      </thead>
      <tbody>
        <tr v-for="(e, i) in entries" :key="i">
          <td>{{ new Date(e.at).toLocaleTimeString() }}</td>
          <td>{{ e.userId }}</td>
          <td>{{ e.permission }}</td>
          <td>{{ e.resourceId || '—' }}</td>
          <td>
            <span class="pill" :data-status="e.allowed ? 'APPROVED' : 'REJECTED'">
              {{ e.allowed ? 'allow' : 'deny' }}
            </span>
          </td>
          <td>{{ e.reasons.join('; ') }}</td>
        </tr>
      </tbody>
    </table>
  </section>
</template>

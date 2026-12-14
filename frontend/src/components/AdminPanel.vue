<script setup>
defineProps({ catalog: { type: Object, required: true } })
</script>

<template>
  <section>
    <p class="muted">
      Role → permission catalog. Note what ADMIN does not have: any
      business permission. System administration and case approval are
      different powers.
    </p>
    <table>
      <thead><tr><th>Role</th><th>Permissions</th></tr></thead>
      <tbody>
        <tr v-for="(permissions, role) in catalog" :key="role">
          <td><strong>{{ role }}</strong></td>
          <td>
            <span class="chips">
              <span v-for="p in permissions" :key="p" class="chip">{{ p }}</span>
            </span>
          </td>
        </tr>
      </tbody>
    </table>
  </section>
</template>

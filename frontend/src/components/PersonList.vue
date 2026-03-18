<script setup>
defineProps({
  empty: {
    type: Boolean,
    default: false
  },
  error: {
    type: String,
    default: ''
  },
  loading: {
    type: Boolean,
    default: false
  },
  persons: {
    type: Array,
    default: () => []
  }
});
</script>

<template>
  <div>
    <p v-if="loading" class="status-card">Loading persons...</p>
    <p v-else-if="error" class="status-card status-card-error">{{ error }}</p>
    <p v-else-if="empty" class="status-card">No persons found.</p>
    <div v-else class="table-wrapper">
      <table>
        <thead>
          <tr>
            <th>Name</th>
            <th>Email</th>
            <th>Phone</th>
            <th>Birth date</th>
            <th>Location</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="person in persons" :key="person.id">
            <td>{{ person.firstName }} {{ person.lastName }}</td>
            <td>{{ person.email }}</td>
            <td>{{ person.phoneNumber || '-' }}</td>
            <td>{{ person.birthDate || '-' }}</td>
            <td>{{ person.city }}, {{ person.country }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

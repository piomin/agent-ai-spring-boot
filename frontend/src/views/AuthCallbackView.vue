<script setup>
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { completeLogin } from '../lib/auth';

const router = useRouter();
const errorMessage = ref('');

onMounted(async () => {
  try {
    await completeLogin();
    await router.replace('/');
  } catch (error) {
    errorMessage.value = error.message || 'Unable to finish the sign-in flow.';
  }
});
</script>

<template>
  <section class="card callback-card">
    <h2>Finishing sign-in</h2>
    <p v-if="!errorMessage" class="section-copy">Processing the authorization response.</p>
    <p v-else class="status-card status-card-error">{{ errorMessage }}</p>
  </section>
</template>

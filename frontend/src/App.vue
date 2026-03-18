<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue';
import { RouterLink, RouterView } from 'vue-router';
import { getCurrentUser, login, logout, onAuthUpdated } from './lib/auth';

const user = ref(null);
const authLoading = ref(true);
const authError = ref('');
let removeAuthListener = () => {};

const isAuthenticated = computed(() => Boolean(user.value?.access_token));
const accessToken = computed(() => user.value?.access_token || '');
const displayName = computed(
  () => user.value?.profile?.preferred_username || user.value?.profile?.name || 'Authenticated user'
);

async function refreshUser() {
  authLoading.value = true;
  authError.value = '';

  try {
    user.value = await getCurrentUser();
  } catch (error) {
    authError.value = error.message || 'Unable to load the current session.';
    user.value = null;
  } finally {
    authLoading.value = false;
  }
}

async function startLogin() {
  authError.value = '';
  await login();
}

async function startLogout() {
  authError.value = '';
  await logout();
}

onMounted(async () => {
  removeAuthListener = onAuthUpdated(() => {
    void refreshUser();
  });

  await refreshUser();
});

onUnmounted(() => {
  removeAuthListener();
});
</script>

<template>
  <div class="shell">
    <header class="app-header">
      <div>
        <p class="eyebrow">Vue 3 + OIDC</p>
        <h1>Persons</h1>
        <p class="subtitle">Protected CRUD client for the Spring Boot persons API.</p>
      </div>
      <div class="auth-actions">
        <span v-if="isAuthenticated" class="user-chip">{{ displayName }}</span>
        <button
          v-if="isAuthenticated"
          class="secondary-button"
          type="button"
          @click="startLogout"
        >
          Sign out
        </button>
        <button
          v-else
          class="primary-button"
          type="button"
          :disabled="authLoading"
          @click="startLogin"
        >
          Sign in
        </button>
      </div>
    </header>

    <p v-if="authError" class="status-card status-card-error">{{ authError }}</p>

    <main>
      <RouterView v-slot="{ Component }">
        <component
          :is="Component"
          :access-token="accessToken"
          :auth-loading="authLoading"
          :is-authenticated="isAuthenticated"
          :user="user"
        />
      </RouterView>
    </main>

    <footer class="app-footer">
      <RouterLink to="/">Home</RouterLink>
    </footer>
  </div>
</template>

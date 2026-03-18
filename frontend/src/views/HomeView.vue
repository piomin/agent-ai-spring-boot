<script setup>
import { computed, ref, watch } from 'vue';
import PersonForm from '../components/PersonForm.vue';
import PersonList from '../components/PersonList.vue';
import { personApi } from '../services/personApi';

const props = defineProps({
  accessToken: {
    type: String,
    default: ''
  },
  authLoading: {
    type: Boolean,
    default: false
  },
  isAuthenticated: {
    type: Boolean,
    default: false
  }
});

const persons = ref([]);
const loadingPersons = ref(false);
const listError = ref('');
const saving = ref(false);
const createError = ref('');
const createSuccess = ref('');
const resetKey = ref(0);

const hasPersons = computed(() => persons.value.length > 0);

async function loadPersons() {
  if (!props.accessToken) {
    return;
  }

  loadingPersons.value = true;
  listError.value = '';

  try {
    persons.value = await personApi.listPersons(props.accessToken);
  } catch (error) {
    listError.value = error.message || 'Unable to load persons.';
    persons.value = [];
  } finally {
    loadingPersons.value = false;
  }
}

async function handleCreate(payload) {
  saving.value = true;
  createError.value = '';
  createSuccess.value = '';

  try {
    const created = await personApi.createPerson(props.accessToken, payload);
    persons.value = [created, ...persons.value];
    createSuccess.value = 'Person saved.';
    resetKey.value += 1;
  } catch (error) {
    createError.value = error.message || 'Unable to save person.';
  } finally {
    saving.value = false;
  }
}

watch(
  () => [props.isAuthenticated, props.accessToken],
  async ([isAuthenticated, accessToken]) => {
    createError.value = '';
    createSuccess.value = '';

    if (!isAuthenticated || !accessToken) {
      persons.value = [];
      listError.value = '';
      return;
    }

    await loadPersons();
  },
  { immediate: true }
);
</script>

<template>
  <section class="content-grid">
    <div class="card">
      <h2>Add person</h2>
      <p class="section-copy">
        Submit a person record to the protected `/api/v1/persons` endpoint.
      </p>
      <p v-if="createError" class="status-card status-card-error">{{ createError }}</p>
      <p v-if="createSuccess" class="status-card status-card-success">{{ createSuccess }}</p>
      <PersonForm
        :disabled="!isAuthenticated || authLoading"
        :reset-key="resetKey"
        :saving="saving"
        @submit-person="handleCreate"
      />
      <p v-if="!isAuthenticated" class="status-card">
        Sign in through the configured OIDC provider to add or read persons.
      </p>
    </div>

    <div class="card">
      <div class="section-heading">
        <div>
          <h2>Persons</h2>
          <p class="section-copy">Current records returned by the API.</p>
        </div>
        <button
          class="secondary-button"
          type="button"
          :disabled="!isAuthenticated || loadingPersons"
          @click="loadPersons"
        >
          Refresh
        </button>
      </div>

      <PersonList
        :empty="!hasPersons"
        :error="listError"
        :loading="loadingPersons"
        :persons="persons"
      />
    </div>
  </section>
</template>

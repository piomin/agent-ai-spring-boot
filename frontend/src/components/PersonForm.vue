<script setup>
import { reactive, ref, watch } from 'vue';

const props = defineProps({
  disabled: {
    type: Boolean,
    default: false
  },
  resetKey: {
    type: Number,
    default: 0
  },
  saving: {
    type: Boolean,
    default: false
  }
});

const emit = defineEmits(['submit-person']);
const validationError = ref('');

const initialForm = () => ({
  firstName: '',
  lastName: '',
  email: '',
  phoneNumber: '',
  birthDate: '',
  city: '',
  country: ''
});

const form = reactive(initialForm());

function resetForm() {
  Object.assign(form, initialForm());
  validationError.value = '';
}

function normalizePayload() {
  return {
    firstName: form.firstName.trim(),
    lastName: form.lastName.trim(),
    email: form.email.trim(),
    phoneNumber: form.phoneNumber.trim(),
    birthDate: form.birthDate,
    city: form.city.trim(),
    country: form.country.trim()
  };
}

function handleSubmit() {
  const payload = normalizePayload();

  if (
    !payload.firstName ||
    !payload.lastName ||
    !payload.email ||
    !payload.phoneNumber ||
    !payload.birthDate ||
    !payload.city ||
    !payload.country
  ) {
    validationError.value =
      'First name, last name, email, phone number, birth date, city, and country are required.';
    return;
  }

  validationError.value = '';
  emit('submit-person', payload);
}

watch(
  () => props.resetKey,
  () => {
    resetForm();
  }
);
</script>

<template>
  <form class="person-form" @submit.prevent="handleSubmit">
    <p v-if="validationError" class="status-card status-card-error">{{ validationError }}</p>

    <label>
      <span>First name</span>
      <input v-model="form.firstName" :disabled="disabled || saving" name="firstName" required />
    </label>

    <label>
      <span>Last name</span>
      <input v-model="form.lastName" :disabled="disabled || saving" name="lastName" required />
    </label>

    <label>
      <span>Email</span>
      <input
        v-model="form.email"
        :disabled="disabled || saving"
        name="email"
        required
        type="email"
      />
    </label>

    <label>
      <span>Phone number</span>
      <input v-model="form.phoneNumber" :disabled="disabled || saving" name="phoneNumber" required />
    </label>

    <label>
      <span>Birth date</span>
      <input
        v-model="form.birthDate"
        :disabled="disabled || saving"
        name="birthDate"
        required
        type="date"
      />
    </label>

    <label>
      <span>City</span>
      <input v-model="form.city" :disabled="disabled || saving" name="city" required />
    </label>

    <label>
      <span>Country</span>
      <input v-model="form.country" :disabled="disabled || saving" name="country" required />
    </label>

    <button class="primary-button" type="submit" :disabled="disabled || saving">
      {{ saving ? 'Saving...' : 'Add person' }}
    </button>
  </form>
</template>

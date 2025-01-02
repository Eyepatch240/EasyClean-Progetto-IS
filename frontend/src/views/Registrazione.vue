<template>
  <div class="registration-container">
    <div class="registration-box">
      <h2>Registrazione</h2>
      <form @submit.prevent="handleSubmit" class="registration-form">
        <div class="form-group">
          <label for="nome">Nome</label>
          <input
              type="text"
              id="nome"
              v-model="nome"
              required
              @blur="validateNome"
              placeholder="Inserisci nome"
              class="form-input"
              :class="{ 'error': nomeError }"
          >
          <span class="error-message" v-if="nomeError">{{ nomeError }}</span>
        </div>

        <div class="form-group">
          <label for="cognome">Cognome</label>
          <input
              type="text"
              id="cognome"
              v-model="cognome"
              required
              @blur="validateCognome"
              placeholder="Inserisci cognome"
              class="form-input"
              :class="{ 'error': cognomeError }"
          >
          <span class="error-message" v-if="cognomeError">{{ cognomeError }}</span>
        </div>

        <div class="form-group">
          <label for="email">Email</label>
          <input
              type="email"
              id="email"
              v-model="email"
              required
              @blur="validateEmail"
              placeholder="Inserisci email"
              class="form-input"
              :class="{ 'error': emailError }"
          >
          <span class="error-message" v-if="emailError">{{ emailError }}</span>
        </div>

        <div class="form-group">
          <label for="password">Password</label>
          <input
              type="password"
              id="password"
              v-model="password"
              required
              @blur="validatePassword"
              placeholder="Inserisci password"
              class="form-input"
              :class="{ 'error': passwordError }"
          >
          <span class="error-message" v-if="passwordError">{{ passwordError }}</span>
        </div>

        <div class="form-group">
          <label for="confirmPassword">Conferma Password</label>
          <input
              type="password"
              id="confirmPassword"
              v-model="confirmPassword"
              required
              @blur="validateConfirmPassword"
              placeholder="Conferma password"
              class="form-input"
              :class="{ 'error': confirmPasswordError }"
          >
          <span class="error-message" v-if="confirmPasswordError">{{ confirmPasswordError }}</span>
        </div>

        <div class="form-group">
          <label for="provincia">Provincia</label>
          <input
              type="text"
              id="provincia"
              v-model="provincia"
              required
              placeholder="Inserisci provincia"
              class="form-input"
          >
        </div>

        <div class="form-group">
          <label for="comune">Comune</label>
          <input
              type="text"
              id="comune"
              v-model="comune"
              required
              placeholder="Inserisci comune"
              class="form-input"
          >
        </div>

        <div class="form-group">
          <label for="via">via</label>
          <input
              type="text"
              id="via"
              v-model="via"
              required
              placeholder="Inserisci via"
              class="form-input"
          >
        </div>

        <div class="form-group">
          <button type="submit" class="login-button" :disabled="!isFormValid">Registrati</button>
        </div>

        <div class="form-links">
          <p>Hai già un account? <router-link to="/login" class="login-link">Accedi</router-link></p>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const nome = ref('')
const cognome = ref('')
const email = ref('')
const password = ref('')
const confirmPassword = ref('')
const provincia = ref('')
const comune = ref('')
const via = ref('')

// Error messages
const nomeError = ref('')
const cognomeError = ref('')
const emailError = ref('')
const passwordError = ref('')
const confirmPasswordError = ref('')

// Regex patterns
const nameRegex = /^[A-z,À-ù '-]{2,30}$/
const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
const passwordRegex = /^(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{6,}$/

// Validation functions
const validateNome = () => {
  if (!nameRegex.test(nome.value)) {
    nomeError.value = 'Il nome deve contenere tra 2 e 30 caratteri e può contenere solo lettere, spazi e trattini'
  } else {
    nomeError.value = ''
  }
}

const validateCognome = () => {
  if (!nameRegex.test(cognome.value)) {
    cognomeError.value = 'Il cognome deve contenere tra 2 e 30 caratteri e può contenere solo lettere, spazi e trattini'
  } else {
    cognomeError.value = ''
  }
}

const validateEmail = () => {
  if (!emailRegex.test(email.value)) {
    emailError.value = 'Inserisci un indirizzo email valido'
  } else {
    emailError.value = ''
  }
}

const validatePassword = () => {
  if (!passwordRegex.test(password.value)) {
    passwordError.value = 'La password deve contenere almeno 6 caratteri, una lettera maiuscola, un numero e un carattere speciale'
  } else {
    passwordError.value = ''
  }
}

const validateConfirmPassword = () => {
  if (password.value !== confirmPassword.value) {
    confirmPasswordError.value = 'Le password non coincidono'
  } else {
    confirmPasswordError.value = ''
  }
}

// Verifica che il form sia valido
const isFormValid = computed(() => {
  return nameRegex.test(nome.value) &&
      nameRegex.test(cognome.value) &&
      emailRegex.test(email.value) &&
      passwordRegex.test(password.value) &&
      password.value === confirmPassword.value &&
      provincia.value.length > 0 &&
      comune.value.length > 0 &&
      via.value.length > 0
})

const handleSubmit = () => {
  if (isFormValid.value) {
    console.log('Form submitted:', {
      nome: nome.value,
      cognome: cognome.value,
      email: email.value,
      password: password.value,
      provincia: provincia.value,
      comune: comune.value,
      via: via.value
    })

    // TODO: Implementare la logica di registrazione
  }
}
</script>

<style scoped>
@import '@/assets/form.css';

.registration-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  padding: 20px;
}

.registration-box {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 400px;
}

.registration-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form-input.error {
  border-color: #dc3545;
}


.error-message {
  color: #dc3545;
  font-size: 0.875rem;
  margin-top: 0.25rem;
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
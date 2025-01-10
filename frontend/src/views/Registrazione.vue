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
          <label for="numTelefono">Numero di telefono</label>
          <input
              type="text"
              id="numTelefono"
              v-model="numTelefono"
              @blur="validateNumTelefono"
              placeholder="Inserisci numero di telefono"
              class="form-input"
              :class="{ 'error': numTelefonoError }"
          >
          <span class="error-message" v-if="numTelefonoError">{{ numTelefonoError }}</span>
        </div>

        <div class="form-group">
          <label for="password">Password</label>
          <div class="password-input-container">
            <input
                :type="showPassword ? 'text' : 'password'"
                id="password"
                v-model="password"
                required
                @blur="validatePassword"
                placeholder="Inserisci password"
                class="form-input"
                :class="{ 'error': passwordError }"
            >
            <button
                type="button"
                class="password-toggle"
                @click="togglePassword"
                :aria-label="showPassword ? 'Nascondi password' : 'Mostra password'"
            >
              <Eye v-if="!showPassword" class="eye-icon"/>
              <EyeOff v-else class="eye-icon"/>
            </button>
          </div>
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
            <select
                id="provincia"
                v-model="provincia"
                required
                class="form-input"
            >
                <option disabled value="" selected>Seleziona provincia</option>
                <option value="MILANO">Milano</option>
                <option value="TORINO">Torino</option>
                <option value="BOLOGNA">Bologna</option>
                <option value="BOLZANO">Bolzano</option>
                <option value="TRENTO">Trento</option>
                <option value="ROMA">Roma</option>
                <option value="VENEZIA">Venezia</option>
            </select>
        </div>

        <div class="form-group">
          <label for="comune">Comune</label>
          <input
              type="text"
              id="comune"
              v-model="citta"
              @blur="validateComune"
              placeholder="Inserisci comune"
              class="form-input"
              :class="{ 'error': comuneError }"
          >
        </div>

        <div class="form-group">
          <label for="via">Via</label>
          <input
              type="text"
              id="via"
              v-model="via"
              @blur="validateVia"
              placeholder="Inserisci via"
              class="form-input"
              :class="{ 'error': viaError }"
          >
        </div>

        <div class="form-group">
          <button type="submit" class="submit-button" :disabled="!isFormValid">Registrati</button>
        </div>

        <div class="form-links">
          <p>Hai già un account? <router-link to="/login" class="login-link">Accedi</router-link></p>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import axios from 'axios'
import { ref, computed } from 'vue'
import router from "@/router/index.js";
import { toast } from "vue3-toastify";
import "vue3-toastify/dist/index.css";
import { Eye, EyeOff } from 'lucide-vue-next';

const errorNotify = () => {
  toast("Errore", {
    type: "error",
    position: "bottom-right",
    autoClose: 1500,
  });
}

const showPassword = ref(false)

const togglePassword = () => {
  showPassword.value = !showPassword.value
}

const nome = ref('')
const cognome = ref('')
const email = ref('')
const numTelefono = ref('')
const password = ref('')
const confirmPassword = ref('')
const provincia = ref('')
const citta = ref('')
const via = ref('')


// Error messages
const nomeError = ref('')
const cognomeError = ref('')
const emailError = ref('')
const numTelefonoError = ref('')
const passwordError = ref('')
const confirmPasswordError = ref('')
const comuneError = ref('')
const viaError = ref('')

// Regex patterns
const nameRegex = /^[A-z,À-ù '-]{2,30}$/
const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
const numTelefonoRegex = /^(([+])?39)?\s?((3[0-9][0-9]))(\d{7})$/ // solo numero italiano
const passwordRegex = /^(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?_&])[A-Za-z\d@$!%*?_&]{6,}$/
const comuneRegex = /^[a-zA-ZÀ-ÿ'\s-,.]+$/
const viaRegex =  /^[a-zA-ZÀ-ÿ0-9,\s'-.]+$/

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

const validateNumTelefono = () => {
  if (!numTelefonoRegex.test(numTelefono.value)) {
    numTelefonoError.value = 'Inserisci un numero di telefono valido'
  } else {
    numTelefonoError.value = ''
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

const validateComune = () => {
  if (!comuneRegex.test(citta.value)) {
    comuneError.value = 'Il comune può contenere solo lettere, spazi, trattini e virgole'
  } else {
    comuneError.value = ''
  }
}

const validateVia = () => {
  if (!viaRegex.test(via.value)) {
    viaError.value = 'La via può contenere solo lettere, numeri, spazi, trattini, apostrofi e punti'
  } else {
    viaError.value = ''
  }
}

// Verifica che il form sia valido
const isFormValid = computed(() => {
  return nameRegex.test(nome.value) &&
      nameRegex.test(cognome.value) &&
      emailRegex.test(email.value) &&
      numTelefonoRegex.test(numTelefono.value) &&
      passwordRegex.test(password.value) &&
      password.value === confirmPassword.value &&
      comuneRegex.test(citta.value) &&
      viaRegex.test(via.value)
})

const handleSubmit = () => {
  if (isFormValid.value) {
    console.log('Form submitted:', {
      nome: nome.value,
      cognome: cognome.value,
      email: email.value,
      numTelefono: numTelefono.value,
      password: password.value,
      confirmPassword: confirmPassword.value,
      provincia: provincia.value,
      citta: citta.value,
      via: via.value
    })

    axios
        .post('https://localhost:8443/signup', {
          nome: nome.value,
          cognome: cognome.value,
          email: email.value,
          cellulare: numTelefono.value,
          password: password.value,
          repeatPassword: confirmPassword.value,
          provincia: provincia.value,
          citta: citta.value,
          via: via.value
        }, {
          withCredentials: true
        })
        .then((response) => console.log(response))
        .then(() => router.push('/login'))
        .catch((error) => {
          console.error(error);
          errorNotify();
        })
  }
}
</script>

<style scoped>
@import '@/assets/form.css';

.registration-container {
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 10vh 0;
  min-height: 90vh;
  padding: 20px;
}

.registration-box {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
  width: 100%;
  max-width: 400px;
}

.registration-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}


.password-input-container {
  position: relative;
  width: 100%;
}

.password-input-container .form-input {
  width: 100%;
  padding-right: 40px; /* Spazio per l'icona */
  box-sizing: border-box;
}

.password-toggle {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  cursor: pointer;
  padding: 0;
  display: flex;
  align-items: center;
  z-index: 2;
}

.eye-icon {
  width: 20px;
  height: 20px;
  color: #666;
}

/* Assicurati che il bottone non interferisca con l'input */
.password-toggle:focus {
  outline: none;
}

.password-toggle:hover .eye-icon {
  color: #333;
}

.form-input.error {
  border-color: #dc3545;
}

.error-message {
  color: #dc3545;
  font-size: 0.875rem;
  margin-top: 0.25rem;
}

select.form-input option[disabled] {
  color: #999;
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
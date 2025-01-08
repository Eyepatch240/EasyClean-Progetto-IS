<template>
  <div class="areaUtente-container">
    <div class="areaUtente-box">
      <h2>Modifica Dati</h2>
      <form @submit.prevent="handleSubmit" class="modificaDati-form">
        <div class="form-group">
          <label for="nome">Nome</label>
          <input
              type="text"
              id="nome"
              v-model="nuovoNome"
              required
              @blur="validateNome"
              placeholder= "Inserisci nome"
              class="form-input"
              :class="{ 'error': nomeError }"
              value="{{user.nome}}"
          >
          <span class="error-message" v-if="nomeError">{{ nomeError }}</span>
        </div>

        <div class="form-group">
          <label for="cognome">Cognome</label>
          <input
              type="text"
              id="cognome"
              v-model="nuovoCognome"
              required
              @blur="validateCognome"
              placeholder="Inserisci cognome"
              class="form-input"
              :class="{ 'error': cognomeError }"
              value="{{user.cognome}}"
          >
          <span class="error-message" v-if="cognomeError">{{ cognomeError }}</span>
        </div>

        <div class="form-group">
          <label for="email">Email</label>
          <input
              type="email"
              id="email"
              v-model="nuovaEmail"
              required
              @blur="validateEmail"
              placeholder="Inserisci email"
              class="form-input"
              :class="{ 'error': emailError }"
              value="{{user.email}}"
          >
          <span class="error-message" v-if="emailError">{{ emailError }}</span>
        </div>

        <div class="form-group">
          <label for="numTelefono">Numero di telefono</label>
          <input
              type="text"
              id="numTelefono"
              v-model="nuovoNumTelefono"
              @blur="validateNumTelefono"
              placeholder="Inserisci numero di telefono"
              class="form-input"
              :class="{ 'error': numTelefonoError }"
              value="{{user.cellulare}}"
          >
          <span class="error-message" v-if="numTelefonoError">{{ numTelefonoError }}</span>
        </div>


        <div class="form-group">
          <label for="provincia">Provincia</label>
          <select
              id="provincia"
              v-model="nuovaProvincia"
              required
              class="form-input"
          >
            <option disabled value="" selected>{{ user.indirizzo.provincia}}</option>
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
              v-model="nuovaCitta"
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
              v-model="nuovaVia"
              @blur="validateVia"
              placeholder="Inserisci via"
              class="form-input"
              :class="{ 'error': viaError }"
          >
        </div>

        <div class="form-group">
          <button type="submit" class="modificaDati-button" :disabled="!isFormValid">Cambia dati</button>
        </div>

        <div class="form-links">
          <p>Vuoi cambiare password? <router-link to="/cambio-password" class="cambioPassword-link">Cambia password</router-link></p>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import axios from 'axios'
import { ref, computed, onMounted, watch } from 'vue'
import router from "@/router/index.js";

const user = ref(null);

// Function to fetch user data
const fetchUser = async () => {
  try {
    const response = await axios.get('https://localhost:8443/users/me', {
      withCredentials: true, // Include cookies for authentication
    });

    // Check if the response contains valid user data
    if (response.data && typeof response.data === 'object' && response.data.nome) {
      user.value = response.data; // Store user data
    } else {
      error.value = 'No user data found'; // Handle case where user data is missing
    }
  } catch (err) {
    // Handle errors (e.g., user not logged in or backend error)
    error.value = err.response?.data || err.message || 'Failed to fetch user data';
  } finally {
    loading.value = false; // Stop loading
  }
};

// Fetch user data when the component is mounted
onMounted(fetchUser);

// Watch for route changes and re-fetch user data
watch(
    () => route.path, // Watch for changes in the route path
    () => {
      fetchUser(); // Re-fetch user data when the route changes
    }
);

const nuovoNome = ref('')
const nuovoCognome = ref('')
const nuovaEmail = ref('')
const nuovoNumTelefono = ref('')
const nuovaProvincia = ref('')
const nuovaCitta = ref('')
const nuovaVia = ref('')


// Error messages
const nomeError = ref('')
const cognomeError = ref('')
const emailError = ref('')
const numTelefonoError = ref('')
const comuneError = ref('')
const viaError = ref('')

// Regex patterns
const nameRegex = /^[A-z,À-ù '-]{2,30}$/
const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
const numTelefonoRegex = /^(([+])?39)?\s?((3[0-9][0-9]))(\d{7})$/ // solo numero italiano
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
      comuneRegex.test(citta.value) &&
      viaRegex.test(via.value)
})

const handleSubmit = () => {
  if (isFormValid.value) {
    console.log('Form submitted:', {
      nuovoNome: nuovoNome.value,
      nuovoCognome: nuovoCognome.value,
      nuovaEmail: nuovaEmail.value,
      nuovoNumTelefono: nuovoNumTelefono.value,
      nuovaProvincia: nuovaProvincia.value,
      nuovaCitta: nuovaCitta.value,
      nuovaVia: nuovaVia.value
    })

    axios
        .put('https://localhost:8443//users/me', {
          nuovoNome: nuovoNome.value,
          nuovoCognome: nuovoCognome.value,
          nuovaEmail: nuovaEmail.value,
          nuovoNumTelefono: nuovoNumTelefono.value,
          nuovaProvincia: nuovaProvincia.value,
          nuovaCitta: nuovaCitta.value,
          nuovaVia: nuovaVia.value
        }, {
          withCredentials: true
        })
        .then((response) => console.log(response))
        .then(() => router.push('/area-utente'))
        .catch((error) => console.error(error))
  }
}
</script>

<style scoped>
@import '@/assets/form.css';

.areaUtente-container {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 10vh;
  min-height: 90vh;
  padding: 20px;
}

.areaUtente-box {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 400px;
}

.modificaDati-form {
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

select.form-input option[disabled] {
  color: #999;
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
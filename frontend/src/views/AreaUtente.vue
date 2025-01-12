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
          >
          <span class="error-message" v-if="cognomeError">{{ cognomeError }}</span>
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
            <option disabled value="" selected>{{nuovaProvincia}}</option>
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
          <button type="submit" class="submit-button" :disabled="!isFormValid">Cambia dati</button>
        </div>

        <div class="form-links">
          <p>Vuoi cambiare password? <router-link to="/cambio-password" class="cambioPassword-link">Cambia password</router-link></p>
        </div>
      </form>

      <div class="eliminaButton-box">
        <button @click="showConfirmationDialog" class="eliminaButton">Elimina Account</button>

        <ConfirmationDialog
            :visible="isConfirmationDialogVisible"
            @confirm="deleteAccount"
            @cancel="hideConfirmationDialog"
        />
      </div>

    </div>
  </div>
</template>

<script setup>
import axios from 'axios'
import { ref, computed, onMounted } from 'vue'
import { toast } from "vue3-toastify";
import "vue3-toastify/dist/index.css";
import ConfirmationDialog from '@/components/confirmationPopup.vue';

const errorNotify = () => {
  toast("Errore", {
    type: "error",
    position: "bottom-right",
    autoClose: 1500,
  });
}

const user = ref(null); // User data

const isConfirmationDialogVisible = ref(false);

const fetchUser = async () => {
  try {
    const response = await axios.get('https://localhost:8443/users/me', {
      withCredentials: true, // Include cookies for authentication
    });

    if (response.data && typeof response.data === 'object' && response.data.nome) {
      user.value = response.data;
      nuovoNome.value = response.data.nome;
      nuovoCognome.value = response.data.cognome;
      nuovoNumTelefono.value = response.data.cellulare;
      nuovaProvincia.value = response.data.indirizzo.provincia;
      nuovaCitta.value = response.data.indirizzo.citta;
      nuovaVia.value = response.data.indirizzo.via;
      console.log(user.value);
    } else {
      error.value = 'No user data found'; // Handle case where user data is missing
    }
  } catch (error) {
    if (error.response && error.response.status === 403) {
      try {
        // Attempt to refresh the token
        await axios.get('https://localhost:8443/refresh-token', {
          withCredentials: true, // Include cookies for token refresh
        });

        // Retry the original request after refreshing the token
        const retryResponse = await axios.get('https://localhost:8443/users/me', {
          withCredentials: true,
        });

        if (retryResponse.data && typeof retryResponse.data === 'object' && retryResponse.data.nome) {
          user.value = retryResponse.data;
          nuovoNome.value = retryResponse.data.nome;
          nuovoCognome.value = retryResponse.data.cognome;
          nuovoNumTelefono.value = retryResponse.data.cellulare;
          nuovaProvincia.value = retryResponse.data.indirizzo.provincia;
          nuovaCitta.value = retryResponse.data.indirizzo.citta;
          nuovaVia.value = retryResponse.data.indirizzo.via;
          console.log(user.value);
        } else {
          error.value = 'No user data found after token refresh';
        }
      } catch (refreshError) {
        console.error("Errore durante il refresh del token:", refreshError);
        error.value = "Si è verificato un errore durante il refresh del token.";
      }
    } else {
      console.error("Errore durante il recupero dei dati dell'utente:", error);
      error.value = "Si è verificato un errore durante il recupero dei dati dell'utente.";
    }
  }
};

// Fetch user data when the component is mounted
onMounted(fetchUser);


const nuovoNome = ref('')
const nuovoCognome = ref('')
const nuovoNumTelefono = ref('')
const nuovaProvincia = ref('')
const nuovaCitta = ref('')
const nuovaVia = ref('')


// Error messages
const nomeError = ref('')
const cognomeError = ref('')
const numTelefonoError = ref('')
const comuneError = ref('')
const viaError = ref('')

// Regex patterns
const nameRegex = /^[A-z,À-ù '-]{2,30}$/
const numTelefonoRegex = /^(([+])?39)?\s?((3[0-9][0-9]))(\d{7})$/ // solo numero italiano
const comuneRegex = /^[a-zA-ZÀ-ÿ'\s-,.]+$/
const viaRegex =  /^[a-zA-ZÀ-ÿ0-9,\s'-.]+$/

const validateNome = () => {
  if (!nameRegex.test(nuovoNome.value)) {
    nomeError.value = 'Il nome deve contenere tra 2 e 30 caratteri e può contenere solo lettere, spazi e trattini'
  } else {
    nomeError.value = ''
  }
}

const validateCognome = () => {
  if (!nameRegex.test(nuovoCognome.value)) {
    cognomeError.value = 'Il cognome deve contenere tra 2 e 30 caratteri e può contenere solo lettere, spazi e trattini'
  } else {
    cognomeError.value = ''
  }
}

const validateNumTelefono = () => {
  if (!numTelefonoRegex.test(nuovoNumTelefono.value)) {
    numTelefonoError.value = 'Inserisci un numero di telefono valido'
  } else {
    numTelefonoError.value = ''
  }
}

const validateComune = () => {
  if (!comuneRegex.test(nuovaCitta.value)) {
    comuneError.value = 'Il comune può contenere solo lettere, spazi, trattini e virgole'
  } else {
    comuneError.value = ''
  }
}

const validateVia = () => {
  if (!viaRegex.test(nuovaVia.value)) {
    viaError.value = 'La via può contenere solo lettere, numeri, spazi, trattini, apostrofi e punti'
  } else {
    viaError.value = ''
  }
}

// Verifica che il form sia valido
const isFormValid = computed(() => {
  return nameRegex.test(nuovoNome.value) &&
      nameRegex.test(nuovoCognome.value) &&
      numTelefonoRegex.test(nuovoNumTelefono.value) &&
      comuneRegex.test(nuovaCitta.value) &&
      viaRegex.test(nuovaVia.value)
})

const handleSubmit = () => {
  if (isFormValid.value) {
    console.log('Form submitted:', {
      nuovoNome: nuovoNome.value,
      nuovoCognome: nuovoCognome.value,
      nuovoNumTelefono: nuovoNumTelefono.value,
      nuovaProvincia: nuovaProvincia.value,
      nuovaCitta: nuovaCitta.value,
      nuovaVia: nuovaVia.value
    })

    axios
        .put('https://localhost:8443/users/me', {
          nome: nuovoNome.value,
          cognome: nuovoCognome.value,
          cellulare: nuovoNumTelefono.value,
          provincia: nuovaProvincia.value,
          citta: nuovaCitta.value,
          via: nuovaVia.value
        }, {
          withCredentials: true
        })
        .then((response) => console.log(response))
        .then(() => window.location.reload())
        .catch((error) => {
          console.error(error);
          errorNotify();
        })
  }
}

const showConfirmationDialog = () => {
  isConfirmationDialogVisible.value = true;
}

const hideConfirmationDialog = () => {
  isConfirmationDialogVisible.value = false;
}

const deleteAccount = async () => {
  try{
      await axios.delete('https://localhost:8443/users/me', {
        withCredentials: true
      })
      window.location.href = '/';
    } catch (error) {
    if (error.response && error.response.status === 403) {
      try {
        // Attempt to refresh the token
        await axios.get('https://localhost:8443/refresh-token', {
          withCredentials: true, // Include cookies for token refresh
        });

        await axios.delete('https://localhost:8443/users/me', {
          withCredentials: true
        });

        window.location.href = '/';

      } catch (refreshError) {
        console.error("Errore durante il refresh del token:", refreshError);
        error.value = "Si è verificato un errore durante il refresh del token.";
      }
    }else{
      console.error("Errore durante l'eliminazione dell'utente dal database:", error);
      error.value = "Si è verificato un errore durante  l'eliminazione dell'utente dal database.";
    }
  }
}
</script>

<style scoped>
@import '@/assets/form.css';

.areaUtente-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 90vh;
  padding: 20px;
}

.areaUtente-box {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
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

.eliminaButton-box{
  margin-top: 30px;
  text-align: center;
}

.eliminaButton{
  background-color: #C83232FF;
  color: white;
  border: none;
  border-radius: 5px;
  padding: 10px 20px;
  cursor: pointer;
}
</style>
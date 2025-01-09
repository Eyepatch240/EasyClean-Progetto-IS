<template>
  <div class="cambioPassword-container">
    <div class="cambioPassword-box">
      <h2>Cambia Password</h2>
      <form @submit.prevent="handleSubmit" class="cambioPassword-form">

        <div class="form-group">
          <label for="password">Password attuale</label>
          <div class="password-input-container">
            <input
                :type="showPasswordAttuale ? 'text' : 'password'"
                id="password"
                v-model="passwordAttuale"
                required
                placeholder="Inserisci password attuale"
                class="form-input"
            >
            <button
                type="button"
                class="password-toggle"
                @click="togglePasswordAttuale"
                :aria-label="showPasswordAttuale ? 'Nascondi password' : 'Mostra password'"
            >
              <Eye v-if="!showPasswordAttuale" class="eye-icon"/>
              <EyeOff v-else class="eye-icon"/>
            </button>
          </div>
        </div>


        <div class="form-group">
          <label for="password">Nuova password</label>
            <div class="password-input-container">
              <input
                  :type="showNewPassword ? 'text' : 'password'"
                  id="password"
                  v-model="newPassword"
                  required
                  @blur="validatePassword"
                  placeholder="Inserisci nuova password"
                  class="form-input"
                  :class="{ 'error': passwordError }"
              >
              <button
                  type="button"
                  class="password-toggle"
                  @click="toggleNewPassword"
                  :aria-label="showNewPassword ? 'Nascondi password' : 'Mostra password'"
              >
                <Eye v-if="!showNewPassword" class="eye-icon"/>
                <EyeOff v-else class="eye-icon"/>
              </button>
            </div>
            <span class="error-message" v-if="passwordError">{{ passwordError }}</span>
          </div>


        <div class="form-group">
          <label for="confirmPassword">Conferma nuova Password</label>
          <input
              type="password"
              id="confirmPassword"
              v-model="confirmNewPassword"
              required
              @blur="validateConfirmPassword"
              placeholder="Conferma nuova password"
              class="form-input"
              :class="{ 'error': confirmPasswordError }"
          >
          <span class="error-message" v-if="confirmPasswordError">{{ confirmPasswordError }}</span>
        </div>

        <div class="form-group">
          <button type="submit" class="submit-button" :disabled="!isFormValid">Conferma</button>
        </div>

      </form>
    </div>
  </div>
</template>

<script setup>
import axios from 'axios'
import { ref, computed } from 'vue'
import { toast } from "vue3-toastify";
import "vue3-toastify/dist/index.css";
import { Eye, EyeOff } from 'lucide-vue-next';
import router from "@/router/index.js";

const successNotify = () => {
  toast("Password modificata con successo", {
    type: "success",
    position: "bottom-right",
    autoClose: 1500,
  });
}

const errorNotify = () => {
  toast("Errore", {
    type: "error",
    position: "bottom-right",
    autoClose: 1500,
  });
}

const showPasswordAttuale = ref(false)
const showNewPassword = ref(false)

const togglePasswordAttuale = () => {
  showPasswordAttuale.value = !showPasswordAttuale.value
}

const toggleNewPassword = () => {
  showNewPassword.value = !showNewPassword.value
}


const passwordAttuale = ref('')
const newPassword = ref('')
const confirmNewPassword = ref('')

const passwordError = ref('')
const confirmPasswordError = ref('')

const passwordRegex = /^(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?_&])[A-Za-z\d@$!%*?_&]{6,}$/

const validatePassword = () => {
  if (!passwordRegex.test(newPassword.value)) {
    passwordError.value = 'La password deve contenere almeno 6 caratteri, una lettera maiuscola, un numero e un carattere speciale'
  } else {
    passwordError.value = ''
  }
}

const validateConfirmPassword = () => {
  if (newPassword.value !== confirmNewPassword.value) {
    confirmPasswordError.value = 'Le password non coincidono'
  } else {
    confirmPasswordError.value = ''
  }
}

//Da implementare una funzione per la verifica della password attuale

const isFormValid = computed(() => {
  return passwordRegex.test(newPassword.value) &&
      newPassword.value === confirmNewPassword.value
})

const handleSubmit = () => {
  if (isFormValid.value) {
    console.log('Form submitted:', {
      passwordAttuale: passwordAttuale.value,
      newPassword: newPassword.value,
      confirmNewPassword: confirmNewPassword.value,
    })

    axios
        .put('https://localhost:8443/users/me', {
          oldPassword: passwordAttuale.value,
          password: newPassword.value,
          repeatPassword: confirmNewPassword.value,
        }, {
          withCredentials: true
        })
        .then((response) => console.log(response))
        .then(() => {
          window.location.reload();
          setTimeout(successNotify, 1000);
        })
        .catch((error) => {
          if (error.response && error.response.status === 403) {
            // Access token is expired, attempt to refresh it
            try {
              // Call the refresh-token endpoint (GET request)
                axios.get('https://localhost:8443/refresh-token', {
                withCredentials: true, // Include cookies for authentication
              });

              // Retry the original request after refreshing the token
              axios.put('https://localhost:8443/users/me', {
                oldPassword: passwordAttuale.value,
                password: newPassword.value,
                repeatPassword: confirmNewPassword.value,
              }, {
                withCredentials: true
              })
                  .then((response) => console.log(response))
                  .then(() => {
                    window.location.reload();
                    setTimeout(successNotify, 1000);
                  })
                  .catch((error) => {
                    console.error("Errore durante la modifca della password", error);
                    error.value = "Si è verificato un errore durante la modifica della password.";
                    errorNotify()
                  })
            } catch (refreshError) {
              console.error("Errore durante il refresh del token:", refreshError);
              error.value = "Si è verificato un errore durante il refresh del token. Effettua il login di nuovo.";
            }
          } else {
            console.error("Errore durante il recupero dei dati dell'utente:", error);
            error.value = "Si è verificato un errore durante il recupero dei dati dell'utente.";
          }
          console.error(error);
          errorNotify()
        })
  }
}
</script>

<style scoped>
@import '@/assets/form.css';

.cambioPassword-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 90vh;
  padding: 20px;
}

.cambioPassword-box {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
  width: 100%;
  max-width: 400px;
}

.cambioPassword-form {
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
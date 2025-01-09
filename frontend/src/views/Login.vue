<template>
  <div class="login-container">
    <div class="login-box">
      <h2>Login</h2>
      <form @submit.prevent="handleSubmit" class="login-form">
        <div class="form-group">
          <label for="email">Email</label>
          <input
              type="email"
              id="email"
              v-model="email"
              required
              placeholder="Inserisci email"
              class="form-input"
          >
        </div>

        <div class="form-group">
          <label for="password">Password</label>
          <div class="password-input-container">
            <input
                :type="showPassword ? 'text' : 'password'"
                id="password"
                v-model="password"
                required
                placeholder="Inserisci password"
                class="form-input password-input"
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
        </div>

        <div class="form-group">
          <button type="submit" class="submit-button">Accedi</button>
        </div>

        <div class="form-links">
          <p>Non hai un account? <router-link to="/registrazione" class="register-link">Registrati</router-link></p>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import axios from 'axios'
import { ref } from 'vue'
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

const email = ref('')
const password = ref('')
const showPassword = ref(false)

const togglePassword = () => {
  showPassword.value = !showPassword.value
}

function handleSubmit() {
  axios
      .post('https://localhost:8443/login', {
        email: email.value,
        password: password.value
      }, {
        withCredentials: true
      })
      .then((response) => console.log(response))
      .then(() => router.push('/'))
      .catch((error) => {
        console.error(error);
        errorNotify();
      });
}
</script>

<style scoped>
@import '@/assets/form.css';

.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 90vh;
  padding: 20px;
}

.login-box {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 400px;
}

.login-form {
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
</style>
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
          <input
              type="password"
              id="password"
              v-model="password"
              required
              placeholder="Inserisci password"
              class="form-input"
          >
        </div>

        <div class="form-group">
          <button type="submit" class="login-button" >Accedi</button>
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

const email = ref('')
const password = ref('')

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
      .catch((error) => console.error(error))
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
</style>
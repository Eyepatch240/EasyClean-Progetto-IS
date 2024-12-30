<template>
  <div class="login-container">
    <div class="login-box">
      <h2>Accedi</h2>
      <form @submit.prevent="handleSubmit" class="login-form">
        <div class="form-group">
          <label for="email">Email</label>
          <input
              type="email"
              id="email"
              v-model="email"
              required
              placeholder="Inserisci la tua email"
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
              placeholder="Inserisci la tua password"
              class="form-input"
          >
        </div>

        <div class="form-group">
          <button type="submit" class="login-button">Accedi</button>
        </div>

        <div class="form-links">
          <a href="#" class="forgot-password">Password dimenticata?</a>
          <p>Non hai un account? <a href="#" class="register-link">Registrati</a></p>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const email = ref('')
const password = ref('')

const handleSubmit = () => {
  console.log('Form submitted:', {
    email: email.value,
    password: password.value
  })
  // Qui aggiungerai la logica di autenticazione
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 80vh;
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

h2 {
  color: var(--vt-c-blue);
  text-align: center;
  margin-bottom: 1.5rem;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

label {
  color: #333;
  font-weight: 500;
}

.form-input {
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  transition: border-color 0.2s;
}

.form-input:focus {
  border-color: var(--vt-c-blue);
  outline: none;
}

.login-button {
  background-color: var(--vt-c-blue);
  color: white;
  padding: 0.75rem;
  border: none;
  border-radius: 4px;
  font-size: 1rem;
  cursor: pointer;
  transition: background-color 0.2s;
}

.login-button:hover {
  background-color: #2527a0;
}

.form-links {
  text-align: center;
  font-size: 0.9rem;
}

.form-links a {
  color: var(--vt-c-blue);
  text-decoration: none;
}

.form-links a:hover {
  text-decoration: underline;
}

.forgot-password {
  display: block;
  margin-bottom: 0.5rem;
}

@media (max-width: 480px) {
  .login-box {
    padding: 1.5rem;
  }
}
</style>
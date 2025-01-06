<script setup>
import logo from '@/assets/img/logo/LogoBianco.png'
import { ref, onMounted } from 'vue';
import axios from 'axios';

const user = ref(null);
const error = ref(null);
const loading = ref(true);

onMounted(async () => {
  try {
    const response = await axios.get('http://localhost:8080/users/me');
    user.value = response.data; // Assuming the response contains user data
  } catch (err) {
    error.value = err.message || 'Failed to fetch user data';
  } finally {
    loading.value = false;
  }
});



</script>

<template>
  <nav class="navbar">
    <div class="navbar-container">
      <!-- Logo  -->
      <router-link to="/" class="navbar-logo"><img :src="logo" alt="logo" /></router-link>
      <!-- Login -->
      <div class="navbar-links">
        <div v-if="loading">Loading...</div>
        <div v-else-if="user.value">{{ user.value.nome }}</div>
        <div v-else><router-link to="/login" class="navbar-link">Login</router-link></div>
      </div>
    </div>
  </nav>
</template>

<style scoped>
nav {
  margin: 0;
  padding: 0;
  font-family: Arial, sans-serif;
  background-color: #3134d1;
  position: fixed;
  width: 100%;
  top: 0;
  z-index: 1000;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  box-sizing: border-box;
}


.navbar-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 100px;
  max-width: 100%;
  box-sizing: border-box;
  height: 60px;
}


.navbar-logo img {
  height: 25px;
  width: auto;
  padding: 0;
  display: block;
}

.navbar-links {
  margin-left: auto; /* Spinge i link verso il lato destro */
  display: flex;
  align-items: center; /* Allinea verticalmente i link */
}

.navbar-link {
  text-decoration: none;
  color: #ffffff;
  padding: 0 20px;
  border-radius: 5px;
  font-size: 18px;
  font-weight: bold;
  height: 25px;
  display: flex;
  align-items: center;
  transition: transform 0.2s ease-in-out;
}

.navbar-link:hover {
  transform: scale(1.1);
}
</style>
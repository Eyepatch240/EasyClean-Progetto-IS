<script setup>
import logo from '@/assets/img/logo/LogoBianco.png';
import { ref, onMounted, watch } from 'vue';
import { useRoute } from 'vue-router'; // Import useRoute to access the current route
import axios from 'axios';

const user = ref(null); // Stores user data if logged in
const error = ref(null); // Stores error messages
const loading = ref(true); // Tracks loading state
const route = useRoute(); // Access the current route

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
</script>

<template>
  <nav class="navbar">
    <div class="navbar-container">
      <!-- Logo  -->
      <router-link to="/" class="navbar-logo"><img :src="logo" alt="logo" /></router-link>
      <!-- Login -->
      <div class="navbar-links">
        <div v-if="user">{{ user.nome }}</div>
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
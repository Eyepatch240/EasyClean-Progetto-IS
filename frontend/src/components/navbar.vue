<script setup>
import logo from '@/assets/img/logo/LogoBianco.png';
import userIcon from '@/assets/img/userIcon.png';
import { ref, onMounted, watch } from 'vue';
import { useRoute } from 'vue-router'; // Import useRoute to access the current route
import axios from 'axios';
import router from "@/router/index.js";

const user = ref(null); // Stores user data if logged in
const error = ref(null); // Stores error messages
const loading = ref(true); // Tracks loading state
const route = useRoute(); // Access the current route
const isAdmin = ref(false);

// Function to fetch user data
const fetchUser = async () => {
  try {
    const response = await axios.get('https://localhost:8443/users/me', {
      withCredentials: true, // Include cookies for authentication
    });

    // Check if the response contains valid user data
    if (response.data && typeof response.data === 'object' && response.data.nome) {
      user.value = response.data; // Store user data
      isAdmin.value = user.value.admin;
    } else {
      error.value = 'No user data found'; // Handle case where user data is missing
    }
  } catch (err) {
    if (err.response && err.response.status === 403) {
      try {
        // Attempt to refresh the token
        await axios.get('https://localhost:8443/refresh-token',  {
          withCredentials: true, // Include cookies for token refresh
        });

        // Retry the original request after refreshing the token
        const retryResponse = await axios.get('https://localhost:8443/users/me', {
          withCredentials: true,
        });

        // Check if the retry response contains valid user data
        if (retryResponse.data && typeof retryResponse.data === 'object' && retryResponse.data.nome) {
          user.value = response.data; // Store user data
          isAdmin.value = user.value.admin;
        } else {
          error.value = 'No user data found after token refresh';
        }
      } catch (refreshError) {
        // Handle errors during token refresh
        error.value = refreshError.response?.data || refreshError.message || 'Failed to refresh token';
      }
    } else {
      // Handle other errors (e.g., user not logged in or backend error)
      error.value = err.response?.data || err.message || 'Failed to fetch user data';
    }
  } finally {
    loading.value = false; // Stop loading
  }
};

// Fetch user data when the component is mounted
onMounted(fetchUser);

// Watch for route changes and re-fetch user data
watch(
    () => route.fullPath, // Watch for changes in the route path
    () => {
      fetchUser(); // Re-fetch user data when the route changes
    }
);

function logout() {
  axios
      .get('https://localhost:8443/logout', {
        withCredentials: true
      })
      .then((response) => {
        console.log(response);
        // Cancella i dati dell'utente dallo stato
        user.value = null;
        // Reindirizza alla homepage
        router.push('/');
        window.location.reload()
      })
      .catch((error) => {
        console.error(error);
        // Gestisci eventuali errori (ad esempio, mostra un messaggio di errore all'utente)
        error.value = 'Si è verificato un errore durante il logout';
      });
}
</script>

<template>
  <nav class="navbar">
    <div class="navbar-container">
      <!-- Logo  -->
      <router-link to="/" class="navbar-logo"><img :src="logo" alt="logo" /></router-link>
      <!-- Login -->
      <div class="navbar-links">
        <div v-if="user" class="user-link">
          <p>{{ user.nome }}</p>
          <img :src="userIcon" alt="userIcon">
          <div class="dropdown-menu">
            <router-link to="/area-utente" class="dropdown-item">Area Utente</router-link>
            <router-link to="/lista-prenotazioni" class="dropdown-item">Storico prenotazioni</router-link>
            <router-link v-if="isAdmin" to="/lista-utenti" class="dropdown-item">Lista Utenti</router-link>
            <router-link v-if="isAdmin" to="/lista-prenotazioni-admin" class="dropdown-item">Prenotazioni Utenti</router-link>
            <button class="dropdown-item" @click="logout">Logout</button>
          </div>
        </div>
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
  margin-left: auto;
  display: flex;
  align-items: center;
}

.navbar-link, .user-link {
  text-decoration: none;
  color: #ffffff;
  padding: 0 20px;
  border-radius: 5px;
  font-size: 20px;
  font-weight: bold;
  height: 25px;
  display: flex;
  align-items: center;
  transition: transform 0.2s ease-in-out;
}

.user-link {
  display: flex;
  gap: 5px;
}

.user-link img {
  height: 20px;
  width: auto;
}

.navbar-link:hover {
  transform: scale(1.1);
}

.user-link {
  display: flex;
  gap: 5px;
  position: relative;
}

.dropdown-menu {
  display: none;
  position: absolute;
  top: 120%;
  right: -20px;
  background-color: white;
  padding: 0;
  border-radius: 8px;
  overflow: hidden;
  z-index: 1000;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  border: 1px solid #e0e0e0;
  transition: opacity 0.3s ease, transform 0.3s ease;
  opacity: 0;
  transform: translateY(-10px);
  white-space: nowrap;
}

.user-link:hover .dropdown-menu {
  display: block;
  opacity: 1;
  transform: translateY(0);
}

.dropdown-item {
  padding: 10px 20px;
  text-decoration: none;
  font-size: 1rem;
  color: #3134d1;
  display: block;
  background: white;
  border: none;
  width: 100%;
  text-align: left;
  cursor: pointer;
  font-weight: normal;
  transition: background-color 0.2s ease, color 0.2s ease;
  white-space: nowrap;
}

.dropdown-item:hover {
  color: white;
  background-color: #3134d1;
}
</style>
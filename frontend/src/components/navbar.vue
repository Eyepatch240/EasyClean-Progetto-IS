<script setup>
import logo from '@/assets/img/LogoBianco.png'
</script>

<template>
  <nav class="navbar">
    <div class="navbar-container">
      <!-- Logo  -->
      <router-link to="/" class="navbar-logo">
        <img :src="logo" alt="logo" />
      </router-link>
      <!-- Link a destra -->
      <div class="navbar-links">
        <router-link to="/login" class="navbar-link">Login</router-link>
      </div>
    </div>
  </nav>
</template>

<style scoped>
nav {
  margin: 0;
  padding: 0;
  font-family: Arial, sans-serif;
  background-color: #3235c8;
  position: fixed;
  width: 100%;
  top: 0;
  z-index: 1000;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  box-sizing: border-box; /* Aggiunto */
}


.navbar-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 100px;
  max-width: 100%; /* Aggiunto */
  box-sizing: border-box; /* Aggiunto */
  height: 60px;
}


.navbar-logo img {
  height: 25px; /* Aumentata l'altezza del logo */
  width: auto;
  padding: 0; /* Rimosso il padding che potrebbe influire sull'allineamento */
  display: block; /* Assicura che l'immagine si comporti come un blocco */
}

.navbar-links {
  margin-left: auto; /* Spinge i link verso il lato destro */
  display: flex; /* Per eventuali altri link in futuro */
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
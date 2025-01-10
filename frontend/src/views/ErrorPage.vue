<script setup>
import ErrorImg from '@/assets/img/ErrorImg.png';
</script>

<template>
  <div class="img-container">
    <h2 class="title">La prenotazione non è andata a buon fine!</h2>
    <div class="button-container">
      <div class="button"><router-link to="/" class="home-link">Home</router-link></div>
      <div class="button"><router-link to="/nuova-prenotazione" class="nuova-prenotazione-link">Riprova</router-link></div>
    </div>
    <img :src="ErrorImg" alt="errorImg" class="success-img">
  </div>
</template>

<style scoped>
@import "@/assets/base.css";
@import "@/assets/SuccErrPages.css";
</style>
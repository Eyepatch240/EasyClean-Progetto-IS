<script setup>
import successImg from '@/assets/img/SuccessImg.png';
</script>

<template>
  <div class="img-container">
    <h2 class="title">La prenotazione è andata a buon fine!</h2>
    <div class="button-container">
      <div class="button"><router-link to="/" class="home-link">Home</router-link></div>
      <div class="button"><router-link to="/lista-prenotazioni" class="lista-prenotazioni-link">Storico Prenotazioni</router-link></div>
    </div>
    <img :src="successImg" alt="successImg" class="success-img">
  </div>
</template>

<style scoped>
@import "@/assets/base.css";
@import "@/assets/SuccErrPages.css";
</style>
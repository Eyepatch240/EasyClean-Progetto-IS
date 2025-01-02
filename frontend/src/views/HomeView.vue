<script setup>
  import prenotazioneImg from '@/assets/img/PrenotazioneImg.png'
</script>

<template>
  <div class="container">
    <div class="prenotazione-container">
      <img :src="prenotazioneImg" alt="prenotazione" class="prenotazione-img" >
      <div class="prenotazione-button"><router-link to="/prenotazione" class="home-link">Prenota</router-link></div>
    </div>
  </div>
</template>

<style scoped>
@import "@/assets/base.css";

.prenotazione-container {
   position: relative;
   margin-top: 50px;
   text-align: center;
}

 .prenotazione-img {
   width: 90%;
   height: auto;
   border-radius: 15px;
 }

.prenotazione-button {
  position: absolute;
  background: #060729;
  border-radius: 20px;
  top: 66.5%; /* Posizione verticale al centro */
  left: 14%; /* Posizione orizzontale al centro */
  transform: translate(-50%, -50%);
  padding: 0.5vw 2.5vw;
  font-size: 1.5vw;
}

@font-face {
  font-family: 'Codec Pro ExtraBold';
  src: url('@/assets/fonts/CodecProExtraBold.woff2') format('woff2');
  font-weight: normal;
  font-style: normal;
}

 .prenotazione-button a {
   color: white;
   font-family: "Codec Pro ExtraBold",serif;
   text-decoration: none;
   transition: transform 0.2s ease-in-out;
 }

.prenotazione-button a:hover {
  transform: scale(1.1);
}

</style>
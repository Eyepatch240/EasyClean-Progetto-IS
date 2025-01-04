<script setup>
  import CarouselComponent from '@/components/carousel.vue';
  import prenotazioneImg from '@/assets/img/HomeImg1.png'
  import comeFunzionaImg from '@/assets/img/HomeImg2.png'
  import intermezzo from '@/assets/img/HomeImg3.png'
</script>

<template>
  <div class="container">
    <div class="prenotazione-container">
      <h2 class="prenotazioneTitle">Pulizia facile, prenotazione veloce!</h2>
      <img :src="prenotazioneImg" alt="prenotazione" class="prenotazione-img" >
      <div class="prenotazione-button"><router-link to="/prenotazione" class="home-link">Prenota</router-link></div>
    </div>

    <div class="come-funziona-container">
      <h3 class="comeFunzionaTitle">Come funziona?</h3>
      <img :src="comeFunzionaImg" alt="come funziona" class="come-funziona-img">
      <p class="cfStep1">Prenoti il giorno <br>più adatto a lei</p>
      <p class="cfStep2">Le verrà assegnato <br> un addetto delle <br> pulizie esperto </p>
      <p class="cfStep3">Ora si rilassi, <br> che a pulire <br> ci pensiamo noi!</p>
    </div>

    <div class="intermezzo-container">
      <img :src="intermezzo" alt="come funziona" class="intermezzo-img">
    </div>


    <div class="areeOperative-container">
      <h3 class="areeOperativeTitle">Dove operiamo?</h3>
      <div class="carousel-wrapper">
        <CarouselComponent />
      </div>
    </div>

  </div>
</template>

<style scoped>
@import "@/assets/base.css";

.prenotazione-container {
  position: relative;
  width: 100%;
}

 .prenotazione-img {
   width: 100%;
   height: auto;
   display: block;
 }

.prenotazioneTitle {
  color: #060729;
  font-size: 4vw;
  position: absolute;
  transform: translate(22.5%, 50%);
}

.prenotazione-button {
  position: absolute;
  background: #060729;
  border-radius: 20px;
  top: 59%;
  left: 33.2%;
  transform: translate(-50%, -50%);
  padding: 0.5vw 3vw;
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

h2, h3{
  font-family: "Codec Pro ExtraBold",serif;
}


.comeFunzionaTitle{
  color: white;
  font-size: 2.5vw;
  transform: translate(-26%, 180%);
}

.come-funziona-container {
  background: #3134d1;
  padding-top: 10vh;
  text-align: center;
  overflow: hidden;
}

.come-funziona-img {
  width: 70%;
  height: auto;
}

.cfStep1, .cfStep2, .cfStep3 {
  font-size: 1.2vw;
  color: #ffffff;
  margin-top: 20px;
}

.cfStep1{
  transform: translate(-31%, -160%);
}

.cfStep2{
  transform: translate(-2%, -200%);
}

.cfStep3{
  transform: translate(30%, -330%);
}

.intermezzo-container {
  width: 100%;
}

.intermezzo-container img {
  width: 100%;
  height: auto;
}

.areeOperative-container {
  text-align: center;
  width: 100%;
  margin: 0 auto;
}

.areeOperativeTitle {
  color: #060729;
  font-size: 2.5vw;
  margin-bottom: 20px;
  transform: translate(-27%, 20%);
}

.carousel-wrapper {
  width: 80%;
  margin: 7vh auto;
}

</style>
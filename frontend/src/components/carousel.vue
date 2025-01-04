<script setup>
import 'vue3-carousel/carousel.css';
import { Carousel, Slide, Navigation } from 'vue3-carousel';

// Importa le immagini
import cittaImg1 from '@/assets/img/citta/cittaImg1.png';
import cittaImg2 from '@/assets/img/citta/cittaImg2.png';
import cittaImg3 from '@/assets/img/citta/cittaImg3.png';
import cittaImg4 from '@/assets/img/citta/cittaImg4.png';
import cittaImg5 from '@/assets/img/citta/cittaImg5.png';
import cittaImg6 from '@/assets/img/citta/cittaImg6.png';
import cittaImg7 from '@/assets/img/citta/cittaImg7.png';

const carouselConfig = {
  itemsToShow: 5,
  wrapAround: true,
};

const slides = [
  { id: 1, image: cittaImg1 },
  { id: 2, image: cittaImg2 },
  { id: 3, image: cittaImg3 },
  { id: 4, image: cittaImg4 },
  { id: 5, image: cittaImg5 },
  { id: 6, image: cittaImg6 },
  { id: 7, image: cittaImg7 },
];
</script>

<template>
  <Carousel v-bind="carouselConfig">
    <Slide v-for="slide in slides" :key="slide.id">
      <div class="carousel__item">
        <img :src="slide.image" :alt="`Città ${slide.id}`" />
      </div>
    </Slide>

    <template #addons>
      <Navigation />
    </template>
  </Carousel>
</template>

<style scoped>
.carousel__item {
  padding: 0 10px;
  box-sizing: border-box;
}

.carousel__item img {
  width: 100%;
  height: auto;
  border-radius: 8px;
}

/* Stile per il contenitore del carosello */
.carousel {
  position: relative;
  padding: 0 40px; /* Aggiungi spazio per le freccette */
}

/* Stile per le freccette di navigazione */
:deep(.carousel__prev),
:deep(.carousel__next) {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background-color: rgb(255, 255, 255); /* Colore di sfondo */
  border: none;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #3235c8;
  font-size: 20px;
  z-index: 10;
}

:deep(.carousel__prev) {
  left: -40px; /* Posiziona la freccia sinistra fuori dal carosello */
}

:deep(.carousel__next) {
  right: -40px; /* Posiziona la freccia destra fuori dal carosello */
}

:deep(.carousel__prev:hover),
:deep(.carousel__next:hover) {
  color: white;
  background-color: rgb(50, 53, 200); /* Cambia colore al passaggio del mouse */
}
</style>
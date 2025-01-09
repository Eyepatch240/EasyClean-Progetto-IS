<template>
  <template>
    <div class="listaPrenotazioni-container">
      <h1 class="listaPrenotazioni-title">Storico Prenotazioni</h1>
      <div class="listaPrenotazioni-box">
        <div v-for="prenotazione in prenotazioni" :key="prenotazione.id" class="prenotazione-item">
          <div class="prenotazione-info">
            <p><strong>Data:</strong> {{ prenotazione.data }}</p>
            <p><strong>Ora:</strong> {{ prenotazione.ora }}</p>
            <p><strong>Durata:</strong> {{ prenotazione.durata }} {{ore}}</p>
            <p><strong>Cadenza:</strong> {{ prenotazione.cadenza }}</p>
            <p><strong>Indirizzo:</strong> {{ prenotazione.indirizzo }}</p>
            <p><strong>Prodotti per la pulizia:</strong> {{ prenotazione.prodottiPulizia ? 'Sì' : 'No' }}</p>
            <p><strong>Stato:</strong> {{ prenotazione.stato }}</p>
          </div>
          <button
              :disabled="isModificaDisabilitata(prenotazione.data)"
              @click="modificaPrenotazione(prenotazione.id)"
          >
            Modifica
          </button>
        </div>
      </div>
    </div>
  </template>
</template>

<script setup>
import {ref, onMounted} from 'vue';
import axios from 'axios';

const prenotazioni = ref([]);
const ore = ref(null);



const fetchPrenotazioni = async () => {

};


// Funzione per controllare se il pulsante di modifica è disabilitato
const isModificaDisabilitata = (dataPrenotazione) => {
  const oraPrenotazione = new Date(dataPrenotazione).getTime();
  const oraAttuale = new Date().getTime();
  const differenzaOre = (oraPrenotazione - oraAttuale) / (1000 * 60 * 60);
  return differenzaOre <= 24;
};

// Carica le prenotazioni quando il componente viene montato
onMounted(() => {
  fetchPrenotazioni();
});
</script>


<style scoped>

</style>
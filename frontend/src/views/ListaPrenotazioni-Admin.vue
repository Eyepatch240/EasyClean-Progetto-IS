<template>
  <div class="prenotazioni-container">
    <h1 class="title">Lista prenotazioni utenti</h1>
    <div class="table-container">
      <table class="prenotazioni-table">
        <thead>
        <tr>
          <th>ID Pren.</th>
          <th>Data</th>
          <th>Orario</th>
          <th>Durata</th>
          <th>Cadenza</th>
          <th>Prodotti</th>
          <th>Indirizzo</th>
          <th>Stato</th>
          <th>Azioni</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="prenotazione in prenotazioni" :key="prenotazione.id">
          <td>{{ prenotazione.id}}</td>
          <td>{{ formatDate(prenotazione.dataEOra) }}</td>
          <td>{{ formatTime(prenotazione.dataEOra) }}</td>
          <td>{{ prenotazione.durata }} ore</td>
          <td>{{ formatCadenza(prenotazione.cadenza) }}</td>
          <td>{{ prenotazione.prodotti ? 'Sì' : 'No' }}</td>
          <td>{{ prenotazione.indirizzo || 'Indirizzo di default' }}</td>
          <td>{{ formatStato(prenotazione.stato) }}</td>
          <td>
            <button
                class="modifica-button"
                :disabled="isButtonDisabled(prenotazione.dataEOra)"
                @click="modificaPrenotazione(prenotazione.id)"
            >
              Modifica
            </button>
          </td>
        </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script>
import axios from 'axios';


export default {
  data() {
    return {
      prenotazioni: []
    };
  },
  created() {
    this.caricaPrenotazioni();
  },
  methods: {
    async caricaPrenotazioni() {
      try {
        const response = await axios.get('https://localhost:8443/prenotazione/all', {
          withCredentials: true
        });
        this.prenotazioni = response.data;
      } catch (error) {
        if (error.response && error.response.status === 403) {
          // Access token is expired, attempt to refresh it
          try {
            // Call the refresh-token endpoint (GET request)
            await axios.get('https://localhost:8443/refresh-token', {
              withCredentials: true, // Include cookies for authentication
            });

            // Retry the original request after refreshing the token
            const response= await axios.get('https://localhost:8443/prenotazione/all', {
              withCredentials: true
            });
            this.prenotazioni = response.data;
          }catch (refreshError) {
            console.error("Errore durante il refresh del token:", refreshError);
            error.value = "Si è verificato un errore durante il refresh del token. Effettua il login di nuovo.";
          }

        } else {
          console.error("Errore durante il recupero delle prenotazioni dell'utente:", error);
          error.value = "Si è verificato un errore durante il recupero delle prenotazioni dell'utente.";
        }
      }
    },
    formatDate(dateTime) {
      return new Date(dateTime).toLocaleDateString('it-IT');
    },
    formatTime(dateTime) {
      return new Date(dateTime).toLocaleTimeString('it-IT', {hour: '2-digit', minute: '2-digit'});
    },
    formatCadenza(cadenza) {
      switch (cadenza) {
        case 'UNA_TANTUM':
          return 'Una tantum';
        case 'SETTIMANALE':
          return 'Settimanale';
        case 'BISETTIMANALE':
          return 'Bisettimanale';
        case 'MENSILE':
          return 'Mensile';
        default:
          return cadenza;
      }
    },
    formatStato(stato) {
      switch (stato) {
        case 'IN_ATTESA':
          return 'In attesa';
        case 'IN_CORSO':
          return 'In corso';
        case 'CONCLUSA':
          return 'Conclusa';
        default:
          return stato;
      }
    },
    isButtonDisabled(dataEOra) {
      const now = new Date();
      const prenotazioneDate = new Date(dataEOra);
      const diffInHours = (prenotazioneDate - now) / (1000 * 60 * 60);
      return diffInHours <= 24;
    },
    modificaPrenotazione(id) {
      this.$router.push({ name: 'modifica-prenotazione', params: { id } });
    }
  }
};
</script>

<style scoped>
@import '@/assets/listaPrenotazioni.css';
</style>
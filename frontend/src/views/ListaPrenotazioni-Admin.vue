<template>
  <div class="prenotazioni-container">
    <h1 class="title">Lista prenotazioni utenti</h1>

    <!-- Input per cercare un'operazione dall'id -->
    <div class="search-container">
      <input
          type="text"
          v-model="searchId"
          placeholder="Cerca per ID o Provincia"
          class="search-input"
      />
    </div>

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
          <th>Provincia</th>
          <th>Comune</th>
          <th>Via</th>
          <th>Stato</th>
          <th>Azioni</th>
          <th></th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="prenotazione in filteredPrenotazioni" :key="prenotazione.id">
          <td>{{ prenotazione.id}}</td>
          <td>{{ formatDate(prenotazione.dataEOra) }}</td>
          <td>{{ formatTime(prenotazione.dataEOra) }}</td>
          <td>{{ prenotazione.durata }} ore</td>
          <td>{{ formatCadenza(prenotazione.cadenza) }}</td>
          <td>{{ prenotazione.prodotti ? 'Sì' : 'No' }}</td>
          <td>{{ prenotazione.indirizzo.provincia }}</td>
          <td>{{ prenotazione.indirizzo.citta }}</td>
          <td>{{ prenotazione.indirizzo.via }}</td>
          <td>{{ formatStato(prenotazione.stato) }}</td>
          <td>
            <button
                class="modifica-button"
                :disabled="prenotazione.stato !== 'IN_ATTESA' || isLessThan24Hours(prenotazione.dataEOra)"
                @click="modificaPrenotazione(prenotazione.id)"
            >
              Modifica
            </button>
          </td>
          <td>
            <button
                class="annulla-button"
                :disabled="prenotazione.stato !== 'IN_ATTESA' || isLessThan24Hours(prenotazione.dataEOra)"
                @click="annullaPrenotazione(prenotazione.id)"
            >
              Annulla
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
import { toast } from "vue3-toastify";
import "vue3-toastify/dist/index.css";

const successNotify = () => {
  toast("La prenotazione dell'utente è stata annullata correttamente", {
    type: "success",
    position: "bottom-right",
    autoClose: 1500,
  });
}

const errorNotify = () => {
  toast("Errore", {
    type: "error",
    position: "bottom-right",
    autoClose: 1500,
  });
}

export default {
  data() {
    return {
      prenotazioni: [],
      searchId: '' // Aggiungi questa proprietà per memorizzare l'ID di ricerca
    };
  },
  computed: {
    // Filtra le prenotazioni in base all'ID inserito
    filteredPrenotazioni() {
      if (!this.searchId) {
        return this.prenotazioni;
      }
      return this.prenotazioni.filter(prenotazione =>
          prenotazione.id.toString().includes(this.searchId) || prenotazione.indirizzo.provincia.toString().toLowerCase().includes(this.searchId.toLowerCase())
      );
    }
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
            const response = await axios.get('https://localhost:8443/prenotazione/all', {
              withCredentials: true
            });
            this.prenotazioni = response.data;
          } catch (refreshError) {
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
      return new Date(dateTime).toLocaleTimeString('it-IT', { hour: '2-digit', minute: '2-digit' });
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
        case 'ANNULLATA':
          return 'Annullata';
        default:
          return stato;
      }
    },
    isLessThan24Hours(dateTime) {
      const now = new Date();
      const prenotazioneDate = new Date(dateTime);
      const diffInHours = (prenotazioneDate - now) / (1000 * 60 * 60); // Differenza in ore
      return diffInHours < 24;
    },
    modificaPrenotazione(id) {
      this.$router.push({ name: 'modifica-prenotazione', params: { id } });
    },
    async annullaPrenotazione(id) {
      try {
        await axios.delete(`https://localhost:8443/prenotazione/${id}`, {
          withCredentials: true
        });
        await this.caricaPrenotazioni();
        successNotify();
      } catch (error) {
        if (error.response && error.response.status === 403) {
          // Access token is expired, attempt to refresh it
          try {
            // Call the refresh-token endpoint (GET request)
            await axios.get('https://localhost:8443/refresh-token', {
              withCredentials: true, // Include cookies for authentication
            });

            // Retry the original request after refreshing the token
            await axios.delete(`https://localhost:8443/prenotazione/${id}`, {
              withCredentials: true
            });
            await this.caricaPrenotazioni();
            successNotify();
          } catch (refreshError) {
            console.error("Errore durante il refresh del token:", refreshError);
            error.value = "Si è verificato un errore durante il refresh del token. Effettua il login di nuovo.";
            errorNotify()
          }

        } else {
          console.error("Errore durante l'annullamento della prenotazione dell'utente:", error);
          error.value = "Si è verificato un errore durante il recupero delle prenotazioni dell'utente.";
          errorNotify()
        }
      }
    }
  }
};
</script>

<style scoped>
@import '@/assets/listaPrenotazioni.css';

.search-container {
  margin-bottom: 30px;
}

.search-input {
  padding: 8px;
  width: 300px;
  border: 1px solid #1c1fb5;
  border-radius: 4px;
  font-size: 16px;
}
</style>
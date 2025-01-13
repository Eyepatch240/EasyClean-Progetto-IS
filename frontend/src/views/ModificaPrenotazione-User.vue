<template>
  <div class="cleaning-booking-container">
    <div class="cleaning-booking-box">
      <h2>Modifica prenotazione</h2>

      <!-- Sezione per l'indirizzo (solo comune e via modificabili) -->
      <div class="address-section">
        <div class="form-group">
          <label for="provincia">Provincia:</label>
          <input type="text" id="provincia" v-model="provincia" class="form-input" readonly>
        </div>

        <div class="form-group">
          <label for="comune">Comune:</label>
          <input type="text" id="comune" v-model="comune" placeholder="Inserisci il comune" class="form-input" required :readonly="cadenza !== 'UNA_TANTUM'" >
        </div>

        <div class="form-group">
          <label for="street">Via:</label>
          <input type="text" id="street" v-model="via" placeholder="Inserisci la via" class="form-input" required :readonly="cadenza !== 'UNA_TANTUM'">
        </div>
      </div>

      <!-- Componente Calendario e Orari -->
      <CalendarTimePicker
          @date-selected="selectDate"
          @time-selected="selectTime"
          :availableTimes="availableTimes"
          :selectedDate="selectedDate"
          :selectedTime="selectedTime"
          :selectedHours="selectedHours"
          :cadenza="cadenza"
          :required="true"
      />

      <!-- Bottone per salvare le modifiche -->
      <button @click="saveChanges" :disabled="!isFormComplete" class="booking-button">Salva modifiche</button>
    </div>
  </div>
</template>

<script>
import axios from 'axios';
import CalendarTimePicker from '@/components/calendar.vue';

export default {
  components: {
    CalendarTimePicker
  },
  data() {
    return {
      provincia: '',
      comune: '',
      via: '',
      cadenza: '',
      selectedDate: '',
      selectedTime: '',
      availableTimes: [],
      selectedHours: '', // non modificabile
      prenotazioneId: null,
    };
  },
  computed: {
    isFormComplete() {
      return this.comune && this.via && this.selectedDate && this.selectedTime;
    }
  },
  async created() {
    // Recupera l'ID della prenotazione dai parametri della route
    this.prenotazioneId = this.$route.params.id;

    // Carica i dati della prenotazione esistente
    await this.loadPrenotazioneData();
  },
  methods: {
    async loadPrenotazioneData() {
      try {
        const response = await axios.get(`https://localhost:8443/prenotazione/${this.prenotazioneId}`, {
          withCredentials: true
        });

        const prenotazione = response.data;

        // Popola i campi con i dati della prenotazione
        this.provincia = prenotazione.indirizzo.provincia.charAt(0).toUpperCase() + prenotazione.indirizzo.provincia.slice(1).toLowerCase();
        this.comune = prenotazione.indirizzo.citta;
        this.via = prenotazione.indirizzo.via;
        this.cadenza = prenotazione.cadenza;
        this.selectedDate = prenotazione.dataEOra.split('T')[0]; // Estrae la data
        this.selectedTime = prenotazione.dataEOra.split('T')[1].substring(0, 5); // Estrae l'orario
        this.selectedHours = prenotazione.durata;

        // Imposta la data corrente nel calendario
        const [year, month, day] = this.selectedDate.split('-');
        this.currentDate = new Date(year, month - 1, day); // Imposta il mese corrente nel calendario

        // Carica gli orari disponibili per la data selezionata
        await this.updateAvailableTimes();
      } catch (error) {
        if (error.response && error.response.status === 403) {
          // Access token is expired, attempt to refresh it
          try {
            await axios.get('https://localhost:8443/refresh-token', {
              withCredentials: true, // Include cookies for authentication
            });

            const response = await axios.get(`https://localhost:8443/prenotazione/${this.prenotazioneId}`, {
              withCredentials: true
            });

            const prenotazione = response.data;

            // Popola i campi con i dati della prenotazione
            this.provincia = prenotazione.indirizzo.provincia.charAt(0).toUpperCase() + prenotazione.indirizzo.provincia.slice(1).toLowerCase();
            this.comune = prenotazione.indirizzo.citta;
            this.via = prenotazione.indirizzo.via;
            this.selectedDate = prenotazione.dataEOra.split('T')[0]; // Estrae la data
            this.selectedTime = prenotazione.dataEOra.split('T')[1].substring(0, 5); // Estrae l'orario
            this.selectedHours = prenotazione.durata;

            // Imposta la data corrente nel calendario
            const [year, month, day] = this.selectedDate.split('-');
            this.currentDate = new Date(year, month - 1, day); // Imposta il mese corrente nel calendario

            // Carica gli orari disponibili per la data selezionata
            await this.updateAvailableTimes();
          } catch (refreshError) {
            console.error("Errore durante il refresh del token:", refreshError);
            this.error = "Si è verificato un errore durante il refresh del token. Effettua il login di nuovo.";
            // Redirect to login or handle logout
            this.$router.push('/login');
          }
        } else {
          console.error("Errore durante il recupero dei dati della prenotazione:", error);
          this.error = "Si è verificato un errore durante il recupero dei dati della prenotazione";
        }
      }
    },
    async updateAvailableTimes() {
      if (this.selectedDate && this.selectedHours) {
        const dateTime = `${this.selectedDate}T00:00:00`.replace(/(\d{4})-(\d{1,2})-(\d{1,2})/, (match, year, month, day) => `${year}-${month.padStart(2, '0')}-${day.padStart(2, '0')}`); // Formato della data
        const payload = {
          dataEOra: dateTime,
          durata: this.selectedHours,
          provincia: this.provincia
        };

        try {
          const response = await axios.post('https://localhost:8443/prenotazione/getSlots', payload, {
            withCredentials: true
          });
          this.availableTimes = response.data;
        } catch (error) {
          console.error('Errore nel recupero degli orari disponibili:', error);
        }
      }
    },
    selectDate(date) {
      if (this.cadenza === 'UNA_TANTUM') {
        this.selectedDate = date.replace(/(\d{4})-(\d{1,2})-(\d{1,2})/, (match, year, month, day) => `${year}-${month.padStart(2, '0')}-${day.padStart(2, '0')}`);
        this.updateAvailableTimes();
      }
    },
    selectTime(time) {
      this.selectedTime = time;
    },
    async saveChanges() {
      if (this.isFormComplete) {
        const payload = {
          id: this.prenotazioneId,
          indirizzo: {
            provincia: this.provincia.toUpperCase(),
            citta: this.comune,
            via: this.via
          },
          dataEOra: `${this.selectedDate}T${this.selectedTime}:00`,
          durata: this.selectedHours
        };

        try {
          await axios.put(`https://localhost:8443/prenotazione/${this.prenotazioneId}`, payload, {
            withCredentials: true
          });

          this.$router.go(-1); // Reindirizza alla pagina precedente
        } catch (error) {
          console.error('Errore durante la modifica della prenotazione:', error);
        }
      }
    }
  }
};
</script>

<style scoped>
@import '@/assets/form.css';

.cleaning-booking-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 90vh;
  padding: 20px;
}

.cleaning-booking-box {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
  width: 100%;
  max-width: 800px;
  margin: 5vh 0;
}

.address-section {
  margin-bottom: 1.5rem;
}

.form-group {
  margin-bottom: 1rem;
}

label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: bold;
}

.form-input {
  padding: 0.75rem;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 1rem;
}

.booking-button {
  width: 100%;
  padding: 0.75rem;
  background-color: #3235c8;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 1rem;
  cursor: pointer;
}

.booking-button:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}
</style>
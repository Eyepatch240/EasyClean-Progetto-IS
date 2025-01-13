<template>
  <div class="cleaning-booking-container">
    <div class="cleaning-booking-box">
      <h2>Nuova prenotazione</h2>

      <!-- Sezione per l'inserimento manuale dell'indirizzo -->
      <div class="address-section">
        <div class="form-group">
          <label for="provincia">Provincia:</label>
          <input type="text" id="provincia" v-model="provincia" class="form-input" readonly>
        </div>

        <div class="form-group">
          <label for="comune">Comune:</label>
          <input type="text" id="comune" v-model="comune" placeholder="Inserisci il comune" class="form-input" required>
        </div>

        <div class="form-group">
          <label for="street">Via:</label>
          <input type="text" id="street" v-model="via" placeholder="Inserisci la via" class="form-input" required>
        </div>
      </div>

      <!-- Sezione per la frequenza di pulizia -->
      <div class="cleaning-frequency">
        <label>Con quale frequenza desideri la pulizia?</label>
        <div class="frequency-options">
          <button v-for="option in frequencyOptions" :key="option.value"
                  :class="{ active: cleaningFrequency === option.value }"
                  @click="cleaningFrequency = option.value">
            {{ option.label }}
          </button>
        </div>
      </div>

      <!-- Selettore del numero di ore (massimo 4) -->
      <div class="hours-selector">
        <label for="hours">Numero di ore:</label>
        <select id="hours" v-model="selectedHours" class="form-input" @change="updateAvailableTimes">
          <option v-for="hour in availableHours" :key="hour" :value="hour">{{ hour }} ore</option>
        </select>
      </div>

      <!-- Componente Calendario e Orari -->
      <CalendarTimePicker
          @date-selected="selectDate"
          @time-selected="selectTime"
          :availableTimes="availableTimes"
          :selectedDate="selectedDate"
          :selectedTime="selectedTime"
          :selectedHours="selectedHours"
          :isNewBooking="true"
          :required="true"
      />

      <div class="avvertenza">
        <p>Attenzione! La prenotazione non sarà annullabile o modificabile se mancano meno di 24 ore</p>
      </div>

      <!-- Sezione per la conferma dei materiali di pulizia (solo per "Una tantum") -->
      <div class="cleaning-materials" v-if="showCleaningMaterials">
        <label>
          <input type="checkbox" v-model="hasCleaningMaterials">
          Ho bisogno dei prodotti per la pulizia (€5)
        </label>
      </div>

      <!-- Riepilogo del pagamento -->
      <div class="payment-summary">
        <h3>Riepilogo del pagamento</h3>
        <p>Costo orario: €10 x {{ selectedHours }} ore = €{{ selectedHours * 10 }}</p>
        <p v-if="hasCleaningMaterials">Costo prodotti per la pulizia: €5</p>
        <p v-if="cleaningFrequency !== 'once'">Questo costo verrà addebitato alla fine di ogni servizio svolto.</p>
        <p><strong>Totale: €{{ totalCost }}</strong></p>
      </div>

      <!-- Bottone per continuare -->
      <button @click="continueBooking" :disabled="!isFormComplete" class="booking-button">Procedi al pagamento</button>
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
      user: null,
      provincia: '',
      comune: '',
      via: '',
      cleaningFrequency: '',
      frequencyOptions: [
        { value: 'UNA_TANTUM', label: 'Una tantum' },
        { value: 'SETTIMANALE', label: 'Settimanale' },
        { value: 'BISETTIMANALE', label: 'Bisettimanale' },
        { value: 'MENSILE', label: 'Mensile' }
      ],
      selectedHours: 1, // Valore predefinito
      availableHours: [1, 2, 3, 4], // Massimo 4 ore
      selectedDate: '', // Inizializza selectedDate
      selectedTime: '', // Inizializza selectedTime
      hasCleaningMaterials: false,
      availableTimes: [], // Array per gli orari disponibili
      responsePayementURL: ''
    };
  },
  mounted() {
    this.fetchUserData(); // Chiama la funzione all'apertura della pagina
  },
  computed: {
    isFormComplete() {
      return this.comune && this.via && this.selectedDate && this.selectedTime && this.cleaningFrequency;
    },
    showCleaningMaterials() {
      // Mostra la sezione solo se la frequenza è "Una tantum"
      return this.cleaningFrequency === 'UNA_TANTUM';
    },
    totalCost() {
      let total = this.selectedHours * 10;
      if (this.hasCleaningMaterials) {
        total += 5;
      }
      return total;
    }
  },
  methods: {
    selectDate(date) {
      this.selectedDate = date;
      this.updateAvailableTimes(); // Aggiorna gli orari disponibili
    },
    selectTime(time) {
      this.selectedTime = time;
    },
    async updateAvailableTimes() {
      if (this.selectedDate && this.selectedHours) {
        const dateTime = `${this.selectedDate}T00:00:00`.replace(/(\d{4})-(\d{1,2})-(\d{1,2})/, (match, year, month, day) => `${year}-${month.padStart(2, '0')}-${day.padStart(2, '0')}`);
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
  async fetchUserData() {
    try {
      // Attempt to fetch user data
      const response = await axios.get('https://localhost:8443/users/me', {
        withCredentials: true, // Include cookies for authentication
      });

      // Save user data
      this.user = response.data;
      this.provincia = this.user.indirizzo.provincia.charAt(0).toUpperCase() + this.user.indirizzo.provincia.slice(1).toLowerCase();
      this.comune = this.user.indirizzo.citta;
      this.via = this.user.indirizzo.via;
    } catch (error) {
      if (error.response && error.response.status === 403) {
        // Access token is expired, attempt to refresh it
        try {
          await axios.get('https://localhost:8443/refresh-token', {
            withCredentials: true, // Include cookies for authentication
          });

          // Retry the original request after refreshing the token
          const retryResponse = await axios.get('https://localhost:8443/users/me', {
            withCredentials: true,
          });

          // Save user data
          this.user = retryResponse.data;
          this.provincia = this.user.indirizzo.provincia.charAt(0).toUpperCase() + this.user.indirizzo.provincia.slice(1).toLowerCase();
          this.comune = this.user.indirizzo.citta;
          this.via = this.user.indirizzo.via;
        } catch (refreshError) {
          console.error("Errore durante il refresh del token:", refreshError);
          this.error = "Si è verificato un errore durante il refresh del token. Effettua il login di nuovo.";
          // Redirect to login or handle logout
          this.$router.push('/login');
        }
      } else {
        console.error("Errore durante il recupero dei dati dell'utente:", error);
        this.error = "Si è verificato un errore durante il recupero dei dati dell'utente.";
      }
    }
  },
    async continueBooking() {
      if (this.isFormComplete) {
        // Logica per procedere con la prenotazione
        const payload = {
          indirizzo: {
            provincia: this.provincia.toUpperCase(),
            citta: this.comune,
            via: this.via
          },
          cadenza: this.cleaningFrequency,
          dataEOra: `${this.selectedDate}T${this.selectedTime}:00`,
          durata: this.selectedHours,
          prodotti: this.hasCleaningMaterials
        };

        try {
          const response = await axios.post('https://localhost:8443/prenotazione', payload, {
            withCredentials: true
          });
          console.log('Prenotazione effettuata:');
          this.responsePayementURL = response.data.checkoutUrl;
          window.location.href = this.responsePayementURL;
        } catch (error) {
          console.error('Errore durante la prenotazione:', error);
        }
      }
    },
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
  margin: 5vh 0 20vh 0;
}

.address-section, .cleaning-frequency, .hours-selector, .cleaning-materials {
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

.frequency-options {
  display: flex;
  gap: 10px;
}

.frequency-options button {
  flex: 1;
  padding: 0.75rem;
  border: 1px solid #ccc;
  border-radius: 4px;
  background-color: #f9f9f9;
  cursor: pointer;
  font-size: 1rem;
}

.frequency-options button.active {
  background-color: #3235c8;
  color: white;
}

.hours-selector select {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 1rem;
}

.avvertenza{
  margin-bottom: 20px;
}

.cleaning-materials label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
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

.payment-summary {
  margin-bottom: 1.5rem;
  padding: 1rem;
  border: 1px solid #ccc;
  border-radius: 4px;
  background-color: #ffffff;
}

.payment-summary h3 {
  margin: 15px 0 20px 0;
  font-size: 1.25rem;
  font-weight: bold;
}

.payment-summary p {
  margin: 0.5rem 0;
}

.payment-summary strong {
  font-weight: bold;
}
</style>
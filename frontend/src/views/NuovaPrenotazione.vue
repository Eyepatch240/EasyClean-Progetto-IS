<template>
  <div class="cleaning-booking-container">
    <div class="cleaning-booking-box">
      <h2>Nuova prenotazione</h2>

      <!-- Sezione per l'inserimento manuale dell'indirizzo -->
      <div class="address-section">
        <div class="form-group">
          <label for="provincia">Provincia:</label>
          <select
              id="provincia"
              v-model="provincia"
              required
              class="form-input"
          >
            <option value=" ">{{  }}</option>
          </select>
        </div>

        <div class="form-group">
          <label for="municipality">Comune:</label>
          <input type="text" id="municipality" v-model="comune" placeholder="Inserisci il comune" class="form-input" required>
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
                  @click="cleaningFrequency = option.value" >
            {{ option.label }}
          </button>
        </div>
      </div>

      <!-- Selettore del numero di ore (massimo 4) -->
      <div class="hours-selector">
        <label for="hours">Numero di ore:</label>
        <select id="hours" v-model="selectedHours" class="form-input">
          <option v-for="hour in availableHours" :key="hour" :value="hour">{{ hour }} ore</option>
        </select>
      </div>

      <!-- Componente Calendario e Orari -->
      <CalendarTimePicker @date-selected="selectDate" @time-selected="selectTime" :required="true" />

      <!-- Sezione per la conferma dei materiali di pulizia -->
      <div class="cleaning-materials">
        <label>
          <input type="checkbox" v-model="hasCleaningMaterials">
          Confermo di avere tutti i materiali necessari per la pulizia a casa.
        </label>
      </div>

      <!-- Bottone per continuare -->
      <button @click="continueBooking" :disabled="!isFormComplete" class="booking-button">Continua</button>
    </div>
  </div>
</template>

<script>
import CalendarTimePicker from '@/components/calendar.vue'

export default {
  components: {
    CalendarTimePicker
  },
  data() {
    return {
      provincia: '',
      comune: '',
      via: '',
      cleaningFrequency: 'once',
      frequencyOptions: [
        { value: 'once', label: 'Una tantum' },
        { value: 'weekly', label: 'Settimanale' },
        { value: 'bi-weekly', label: 'Ogni 2 settimane' },
        { value: 'monthly', label: 'Ogni 4 settimane' }
      ],
      selectedHours: 1, // Valore predefinito
      availableHours: [1, 2, 3, 4], // Massimo 4 ore
      selectedDate: '',
      selectedTime: '',
      hasCleaningMaterials: false
    };
  },
  computed: {
    isFormComplete() {
      return this.provincia && this.comune && this.via && this.selectedDate && this.selectedTime;
    }
  },
  methods: {
    continueBooking() {
      if (this.isFormComplete) {
        // Logica per procedere con la prenotazione
        console.log('Prenotazione confermata:', {
          provincia: this.provincia,
          comune: this.comune,
          via: this.via,
          cleaningFrequency: this.cleaningFrequency,
          selectedHours: this.selectedHours,
          selectedDate: this.selectedDate,
          selectedTime: this.selectedTime,
          hasCleaningMaterials: this.hasCleaningMaterials
        });
      }
    },
    selectDate(date) {
      this.selectedDate = date;
    },
    selectTime(time) {
      this.selectedTime = time;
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
</style>
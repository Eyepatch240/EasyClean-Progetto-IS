<template>
  <div class="calendar-time-picker">
    <!-- Selettore del Mese -->
    <div class="month-selector">
      <button @click="prevMonth" class="prevMonth" :disabled="!isNewBooking && cadenza !== 'UNA_TANTUM'">&lt;</button>
      <span>{{ currentMonthName }} {{ currentYear }}</span>
      <button @click="nextMonth" class="nextMonth" :disabled="!isNewBooking && cadenza !== 'UNA_TANTUM'">&gt;</button>
    </div>

    <!-- Griglia dei Giorni -->
    <div class="calendar-grid">
      <div v-for="day in daysInMonth" :key="day"
           :class="[
               'day',
               {
                   selected: isSelectedDay(day),
                   disabled: !isDayAvailable(day) || (!isNewBooking && cadenza !== 'UNA_TANTUM'),
                   prenotazione: isSelectedDay(day)
               }
           ]"
           @click="selectDay(day)">
        {{ day }}
      </div>
    </div>

    <!-- Selettore dell'Ora -->
    <div class="time-slots">
      <button v-for="(time, index) in timeSlots" :key="time"
              :class="[
                  'time-slot',
                  {
                      selected: selectedTime === time,
                      'prenotazione-time': isPrenotazioneTime(time)
                  }
              ]"
              :disabled="disabledTimeSlots[index]"
              @click="selectTime(time)">
        {{ time }}
      </button>
    </div>
  </div>
</template>

<script>
export default {
  props: {
    availableTimes: {
      type: Array,
      default: () => []
    },
    selectedHours: {
      type: Number,
      default: 1
    },
    selectedDate: {
      type: String,
      default: ''
    },
    selectedTime: {
      type: String,
      default: ''
    },
    cadenza: {
      type: String,
      default: ''
    },
    isNewBooking: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      currentDate: this.selectedDate ? new Date(this.selectedDate) : new Date(),
      timeSlots: ['08:00', '09:00', '10:00', '11:00', '12:00', '13:00', '14:00', '15:00', '16:00', '17:00', '18:00']
    };
  },
  computed: {
    currentMonthName() {
      return this.currentDate.toLocaleString('default', { month: 'long' }).charAt(0).toUpperCase() + this.currentDate.toLocaleString('default', { month: 'long' }).slice(1);
    },
    currentYear() {
      return this.currentDate.getFullYear();
    },
    daysInMonth() {
      const year = this.currentDate.getFullYear();
      const month = this.currentDate.getMonth();
      const date = new Date(year, month + 1, 0);
      return Array.from({ length: date.getDate() }, (_, i) => i + 1);
    },
    disabledTimeSlots() {
      return this.timeSlots.map((time, index) => {
        const timeSlotHour = parseInt(time.split(':')[0]);

        // Disabilita gli orari in base al numero di ore selezionate
        if (this.selectedHours === 4 && timeSlotHour >= 16) {
          return true; // Disabilita 16:00, 17:00, 18:00
        } else if (this.selectedHours === 3 && timeSlotHour >= 17) {
          return true; // Disabilita 17:00, 18:00
        } else if (this.selectedHours === 2 && timeSlotHour >= 18) {
          return true; // Disabilita 18:00
        }

        // Disabilita anche gli slot non disponibili dalla API
        return !this.availableTimes[index];
      });
    }
  },
  watch: {
    selectedDate(newDate) {
      if (newDate) {
        this.currentDate = new Date(newDate);
      }
    }
  },
  methods: {
    prevMonth() {
      this.currentDate = new Date(this.currentDate.getFullYear(), this.currentDate.getMonth() - 1, 1);
    },
    nextMonth() {
      this.currentDate = new Date(this.currentDate.getFullYear(), this.currentDate.getMonth() + 1, 1);
    },
    selectDay(day) {
      if ((this.isNewBooking || this.cadenza === 'UNA_TANTUM') && this.isDayAvailable(day)) {
        const formattedDate = `${this.currentYear}-${String(this.currentDate.getMonth() + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
        this.$emit('date-selected', formattedDate);
      }
    },
    selectTime(time) {
      if (!this.disabledTimeSlots[this.timeSlots.indexOf(time)]) {
        this.$emit('time-selected', time);
      }
    },
    isDayAvailable(day) {
      const today = new Date();
      const selectedDate = new Date(this.currentDate.getFullYear(), this.currentDate.getMonth(), day);
      return selectedDate > today;
    },
    isSelectedDay(day) {
      if (!this.selectedDate) return false;
      const [year, month, selectedDay] = this.selectedDate.split('-');
      return this.currentDate.getFullYear() === parseInt(year) &&
          this.currentDate.getMonth() + 1 === parseInt(month) &&
          day === parseInt(selectedDay);
    },
    isPrenotazioneTime(time) {
      if (!this.selectedTime) return false;
      return time === this.selectedTime;
    }
  }
};
</script>

<style scoped>
.calendar-time-picker {
  margin: 4vh 0;
}

.month-selector {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.prevMonth, .nextMonth {
  background: white;
  border: none;
  border-radius: 4px;
  padding: 5px 10px;
  cursor: pointer;
}

.prevMonth:hover, .nextMonth:hover {
  background: #3235c8;
  color: white;
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 5px;
}

.day, .time-slot {
  padding: 10px;
  text-align: center;
  border: 1px solid #ccc;
  background: white;
  border-radius: 4px;
  cursor: pointer;
}

.day.selected, .time-slot.selected {
  background-color: #3235c8;
  color: white;
}

.day.disabled, .time-slot:disabled {
  background-color: #f0f0f0;
  color: #ccc;
  cursor: default;
}

.day.prenotazione {
  background-color: #3235c8 !important;
  color: white !important;
  cursor: default;
}

.time-slot.prenotazione-time {
  background-color: #3235c8 !important;
  color: white !important;
  cursor: default;
}

.time-slots {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-top: 10px;
}
</style>
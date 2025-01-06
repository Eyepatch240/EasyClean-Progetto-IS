<template>
  <div class="calendar-time-picker">
    <!-- Selettore del Mese -->
    <div class="month-selector">
      <button @click="prevMonth" class="prevMonth">&lt;</button>
      <span>{{ currentMonthName }} {{ currentYear }}</span>
      <button @click="nextMonth" class="nextMonth">&gt;</button>
    </div>

    <!-- Griglia dei Giorni -->
    <div class="calendar-grid">
      <div v-for="day in daysInMonth" :key="day"
           :class="['day', { selected: selectedDate === day, disabled: !isDayAvailable(day) }]"
           @click="selectDay(day)">
        {{ day }}
      </div>
    </div>

    <!-- Selettore dell'Ora -->
    <div class="time-slots">
      <div v-for="time in timeSlots" :key="time"
           :class="['time-slot', { selected: selectedTime === time, disabled: !isTimeAvailable(time) }]"
           @click="selectTime(time)">
        {{ time }}
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      currentDate: new Date(),
      selectedDate: null,
      selectedTime: null,
      timeSlots: ['08:00', '08:30', '09:00', '09:30', '10:00', '10:30', '11:00', '11:30', '12:00', '12:30', '13:00', '13:30', '14:00', '14:30', '15:00', '15:30', '16:00', '16:30', '17:00', '17:30', '18:00']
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
      if (this.isDayAvailable(day)) {
        this.selectedDate = day;
        this.$emit('date-selected', `${this.currentYear}-${this.currentDate.getMonth() + 1}-${day}`);
      }
    },
    selectTime(time) {
      if (this.isTimeAvailable(time)) {
        this.selectedTime = time;
        this.$emit('time-selected', time);
      }
    },
    isDayAvailable(day) {
      // Logica per determinare se il giorno è disponibile - da modificare
      return true;
    },
    isTimeAvailable(time) {
      // Logica per determinare se l'orario è disponibile - da modificare
      return true;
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

.prevMonth, .nextMonth{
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
  border-radius: 4px;
  cursor: pointer;
}

.day.selected, .time-slot.selected {
  background-color: #3235c8;
  color: white;
}

.day.disabled, .time-slot.disabled {
  background-color: #f0f0f0;
  color: #ccc;
  cursor: not-allowed;
}

.time-slots {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-top: 10px;
}
</style>
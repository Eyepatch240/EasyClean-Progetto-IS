<template>
  <div v-if="visible" class="confirmation-dialog">
    <div class="dialog-content">
      <h2>Sei sicuro?</h2>
      <p> Eliminando l'account perderai i tuoi dati e sarai disconnesso dal sito.</p>
      <button @click="cancel" class="cancelButton">Annulla</button>
      <button @click="confirm" class="confirmButton">Conferma</button>
    </div>
  </div>
</template>

<script setup>
import { defineProps, defineEmits } from 'vue';

// Definisci le props
const props = defineProps({
  visible: {
    type: Boolean,
    required: true,
  },
});

// Definisci gli eventi
const emit = defineEmits(['confirm', 'cancel']);

// Funzioni per gestire i click
const confirm = () => {
  emit('confirm');
};

const cancel = () => {
  emit('cancel');
};
</script>

<style scoped>
.confirmation-dialog {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
}

.dialog-content {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;

}

button {
  margin: 10px 30px;
  padding: 10px 20px;
  cursor: pointer;
}

.cancelButton {
  background-color: #1c1fb5;
  color: white;
  border: none;
  border-radius: 5px;
}

.confirmButton {
  background-color: #C83232FF;
  color: white;
  border: none;
  border-radius: 5px;
}
</style>
<template>
  <div class="prenotazioni-container">
    <h1 class="title">Lista prenotazioni utenti</h1>

    <!-- Input per cercare un'operazione dall'id -->
    <div class="search-container">
      <input
          type="text"
          v-model="searchId"
          placeholder="Cerca per ID Utente"
          class="search-input"
      />
    </div>

    <div class="table-container">
      <table class="prenotazioni-table">
        <thead>
        <tr>
          <th>ID Utente</th>
          <th>Nome</th>
          <th>Cognome</th>
          <th>Email</th>
          <th>Azioni</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="user in filteredUsers" :key="user.id">
          <td>{{ user.id}}</td>
          <td>{{ user.nome }}</td>
          <td>{{ user.cognome }}</td>
          <td>{{ user.email }}</td>
          <td>
            <button
                class="annulla-button"
                @click="eliminaUtente(user.id)"
            >
              Elimina utente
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
import router from "@/router/index.js";

const successNotify = () => {
  toast("L'utente è stato eliminato correttamente", {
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
      utenti: [],
      searchId: '' // Aggiungi questa proprietà per memorizzare l'ID di ricerca
    };
  },
  computed: {
    // Filtra gli utenti in base all'ID inserito
    filteredUsers() {
      if (!this.searchId) {
        return this.utenti;
      }
      return this.utenti.filter(utente =>
          utente.id.toString().includes(this.searchId)
      );
    }
  },
  created() {
    this.caricaUtenti();
  },
  methods: {
    async caricaUtenti() {
      try {
        const response = await axios.get('https://localhost:8443/users/all', {
          withCredentials: true
        });
        this.utenti = response.data;
      } catch (error) {
        if (error.response && error.response.status === 403) {
          // Access token is expired, attempt to refresh it
          try {
            // Call the refresh-token endpoint (GET request)
            await axios.get('https://localhost:8443/refresh-token', {
              withCredentials: true, // Include cookies for authentication
            });

            // Retry the original request after refreshing the token
            const response = await axios.get('https://localhost:8443/users/all', {
              withCredentials: true
            });
            this.utenti = response.data;
          } catch (refreshError) {
            console.error("Errore durante il refresh del token:", refreshError);
            error.value = "Si è verificato un errore durante il refresh del token. Effettua il login di nuovo.";
          }

        } else {
          console.error("Errore durante il recupero dei dati degli utenti:", error);
          error.value = "Si è verificato un errore durante il recupero dei dati degli utenti.";
        }
      }
    },
    async eliminaUtente(id) {
      try {
        await axios.delete(`https://localhost:8443/users/${id}`, {
          withCredentials: true
        });
        successNotify();
        this.caricaUtenti();
      } catch (error) {
        if (error.response && error.response.status === 403) {
          // Access token is expired, attempt to refresh it
          try {
            // Call the refresh-token endpoint (GET request)
            await axios.get('https://localhost:8443/refresh-token', {
              withCredentials: true, // Include cookies for authentication
            });

            // Retry the original request after refreshing the token
            await axios.delete(`https://localhost:8443/users/${id}`, {
              withCredentials: true
            });
            successNotify();
            this.caricaUtenti();
          } catch (refreshError) {
            console.error("Errore durante il refresh del token:", refreshError);
            error.value = "Si è verificato un errore durante il refresh del token. Effettua il login di nuovo.";
            errorNotify()
          }

        } else {
          console.error("Errore durante l'eliminazione di un utente dal database:", error);
          error.value = "Si è verificato un errore durante l'eliminazione di un utente dal database.";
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
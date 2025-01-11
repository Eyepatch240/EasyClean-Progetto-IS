import { createRouter, createWebHistory } from 'vue-router';
import Home from '@/views/HomeView.vue';
import AboutUs from '@/views/AboutUs.vue';
import Login from '@/views/Login.vue';
import Registrazione from '@/views/Registrazione.vue';
import Privacy from '@/views/Privacy.vue';
import Careers from '@/views/Careers.vue';
import Support from '@/views/Support.vue';
import NuovaPrenotazione from "@/views/NuovaPrenotazione.vue";
import AreaUtente from "@/views/AreaUtente.vue";
import cambioPassword from "@/views/CambioPassword.vue";
import listaPrenotazioni from "@/views/ListaPrenotazioni-User.vue";
import modificaPrenotazione from "@/views/ModificaPrenotazione-User.vue";
import listaPrenotazioniAdmin from "@/views/ListaPrenotazioni-Admin.vue";
import successPage from "@/views/SuccessPage.vue";
import errorPage from "@/views/ErrorPage.vue";
import listaUtenti from "@/views/ListaUtenti.vue";

const routes = [
  {
    path: '/',
    component: Home,
    name: 'home',
    meta: { title: '' }
  },
  {
    path: '/aboutUs',
    component: AboutUs,
    name: 'about-us',
    meta: { title: 'AboutUs' }
  },
  {
    path: '/login',
    component: Login,
    name: 'login',
    meta: { title: 'Login' }
  },
  {
    path: '/registrazione',
    component: Registrazione,
    name: 'registrazione',
    meta: { title: 'Registrazione' }
  },
  {
    path: '/privacy',
    component: Privacy,
    name: 'privacy',
    meta: { title: 'Privacy Policy' }
  },
  {
    path: '/careers',
    component: Careers,
    name: 'careers',
    meta: { title: 'WorkWithUs' }
  },
  {
    path: '/support',
    component: Support,
    name: 'support',
    meta: { title: 'Assistenza' }
  },
  {
    path: '/nuova-prenotazione',
    component: NuovaPrenotazione,
    name: 'nuova-prenotazione',
    meta: { title: 'Nuova Prenotazione' }
  },
  {
    path: '/area-utente',
    component: AreaUtente,
    name: 'area-utente',
    meta: { title: 'Area Utente' }
  },
  {
    path: '/cambio-password',
    component: cambioPassword,
    name: 'cambio-password',
    meta: { title: 'Cambio Password' }
  },
  {
    path: '/lista-prenotazioni',
    component: listaPrenotazioni,
    name: 'lista-prenotazioni',
    meta: { title: 'Lista Prenotazioni' }
  },
  {
    path: '/modifica-prenotazione/:id',
    component: modificaPrenotazione,
    name: 'modifica-prenotazione',
    meta: { title: 'Modifica Prenotazione' }
  },
  {
    path: '/lista-prenotazioni-admin',
    component: listaPrenotazioniAdmin,
    name: 'lista-prenotazioni-admin',
    meta: { title: 'Lista Prenotazioni - Admin' }
  },
  {
    path: '/successPage',
    component: successPage,
    name: 'successPage',
    meta: { title: 'Prenotazione effettuata' }
  },
  {
    path: '/errorPage',
    component: errorPage,
    name: 'errorPage',
    meta: { title: 'Errore prenotazione' }
  },
  {
    path: '/lista-utenti',
    component: listaUtenti,
    name: 'lista-utenti',
    meta: { title: 'Lista Utenti - Admin' }
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    // Se c'è una posizione salvata (ad esempio, quando si usa il tasto indietro),
    // ritorna a quella posizione, altrimenti scrolla in cima alla pagina.
    if (savedPosition) {
      return savedPosition;
    } else {
      return { top: 0 };
    }
  }
});

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} | EasyClean` : 'EasyClean';
  next();
});

export default router;
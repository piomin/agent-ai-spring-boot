import { createRouter, createWebHistory } from 'vue-router';
import AuthCallbackView from './views/AuthCallbackView.vue';
import HomeView from './views/HomeView.vue';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView
    },
    {
      path: '/auth/callback',
      name: 'auth-callback',
      component: AuthCallbackView
    }
  ]
});

export default router;

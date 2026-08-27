import { createRouter, createWebHistory } from "vue-router";
import { useAuthStore } from "../stores/auth.js";

// IMPORT PAGES
import HomeView from "../pages/HomeView.vue";


// ROUTES
const routes = [
  { path: "/", name: "home", component: HomeView },

  { path: "/shop", name: "shop", component: () => import("../pages/ShopView.vue") },

  {
    path: "/product/:id",
    name: "product",
    component: () => import("../pages/ProductView.vue"),
    props: true
  },

  { path: "/cart", name: "cart", component: () => import("../pages/CartView.vue") },

  { path: "/login", name: "login", component: () => import("../pages/LoginView.vue") },
  { path: "/register", name: "register", component: () => import("../pages/RegisterView.vue") },

  {
    path: "/profile",
    name: "profile",
    component: () => import("../pages/ProfileView.vue"),
    meta: { requiresAuth: true },
  },

  {
    path: "/:pathMatch(.*)*",
    name: "not-found",
    component: () => import("../pages/NotFoundView.vue"),
  },
];


// ROUTER CONFIG
const router = createRouter({
  history: createWebHistory(),
  routes,

  // SCROLL FIX (KTU TA RREGULLON PROBLEMIN 100%)
  scrollBehavior(to, from, savedPosition) {
    // Nëse kthehesh mbrapa → ruaje pozicionin
    if (savedPosition) {
      return savedPosition;
    }

    // Nëse ka hash (p.sh. /#about) → scroll te elementi, me offset për navbar-in floating
    if (to.hash) {
      return { el: to.hash, top: 100, behavior: "smooth" };
    }

    // Gjithmonë kthe në TOP kur ndryshon ruterin
    return { top: 0, behavior: "smooth" };
  },
});

router.beforeEach((to) => {
  const authStore = useAuthStore();
  const requiresAuth = to.matched.some((route) => route.meta.requiresAuth);
  if (requiresAuth && !authStore.isAuthenticated) {
    return { name: "login", query: { redirect: to.fullPath } };
  }
  return true;
});

export default router;

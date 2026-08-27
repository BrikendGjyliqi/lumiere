import { createRouter, createWebHistory } from "vue-router"
import { useAuthStore } from "../stores/auth.js"

const routes = [
  {
    path: "/login",
    name: "login",
    component: () => import("../pages/LoginView.vue"),
  },
  {
    path: "/",
    component: () => import("../layouts/AdminLayout.vue"),
    meta: { requiresAuth: true },
    children: [
      { path: "", redirect: { name: "dashboard" } },
      { path: "dashboard", name: "dashboard", component: () => import("../pages/DashboardView.vue") },
      { path: "products", name: "products", component: () => import("../pages/products/ProductListView.vue") },
      { path: "products/new", name: "product-new", component: () => import("../pages/products/ProductFormView.vue") },
      {
        path: "products/:id/edit",
        name: "product-edit",
        component: () => import("../pages/products/ProductFormView.vue"),
        props: true,
      },
      { path: "inventory", name: "inventory", component: () => import("../pages/inventory/InventoryOverview.vue") },
      { path: "orders", name: "orders", component: () => import("../pages/orders/OrderListView.vue") },
      {
        path: "orders/:id",
        name: "order-detail",
        component: () => import("../pages/orders/OrderDetailView.vue"),
        props: true,
      },
      { path: "customers", name: "customers", component: () => import("../pages/customers/CustomerListView.vue") },
      { path: "appointments", name: "appointments", component: () => import("../pages/appointments/AppointmentCalendar.vue") },
      { path: "prescriptions", name: "prescriptions", component: () => import("../pages/prescriptions/CustomerPrescriptions.vue") },
      { path: "lenses", name: "lenses", component: () => import("../pages/lenses/LensListView.vue") },
      { path: "lenses/new", name: "lens-new", component: () => import("../pages/lenses/LensFormView.vue") },
      { path: "lenses/:id/edit", name: "lens-edit", component: () => import("../pages/lenses/LensFormView.vue"), props: true },
      { path: "lens-coatings", name: "lens-coatings", component: () => import("../pages/lenses/CoatingListView.vue") },
      { path: "optical-orders", name: "optical-orders", component: () => import("../pages/optical-orders/OpticalOrderListView.vue") },
      { path: "optical-orders/new", name: "optical-order-new", component: () => import("../pages/optical-orders/OpticalOrderFormView.vue") },
      {
        path: "optical-orders/:id",
        name: "optical-order-detail",
        component: () => import("../pages/optical-orders/OpticalOrderDetailView.vue"),
        props: true,
      },
    ],
  },
  {
    path: "/pos",
    name: "pos",
    component: () => import("../pages/pos/PosView.vue"),
    meta: { requiresAuth: true },
  },
  { path: "/:pathMatch(.*)*", redirect: "/" },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  },
})

router.beforeEach((to) => {
  const authStore = useAuthStore()
  const requiresAuth = to.matched.some((route) => route.meta.requiresAuth)
  const signedIn = authStore.isAuthenticated && authStore.isAdmin

  if (requiresAuth && !signedIn) {
    return { name: "login", query: { redirect: to.fullPath } }
  }

  if (to.name === "login" && signedIn) {
    return { name: "dashboard" }
  }

  return true
})

export default router

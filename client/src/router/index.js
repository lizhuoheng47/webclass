import { createRouter, createWebHistory } from 'vue-router';
import Home from '../views/Home.vue';
import Login from '../views/Login.vue';
import Register from '../views/Register.vue';
import Dashboard from '../views/Dashboard.vue';
import GraphSpace from '../views/GraphSpace.vue';
import UserProfile from '../views/UserProfile.vue';
import ForgotPassword from '../views/ForgotPassword.vue';
import Notebooks from '../views/Notebooks.vue';
import NotebookDetail from '../views/NotebookDetail.vue';

const routes = [
    { path: '/', component: Home },
    { path: '/login', component: Login },
    { path: '/register', component: Register },
    { path: '/forgot-password', component: ForgotPassword },
    { path: '/dashboard', component: Dashboard },
    { path: '/graph', component: GraphSpace },
    { path: '/profile', component: UserProfile },
    { path: '/notebooks', component: Notebooks },
    { path: '/notebooks/:id', component: NotebookDetail }
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

// Simple auth guard
router.beforeEach((to, from, next) => {
    const publicPages = ['/', '/login', '/register'];
    const authRequired = !publicPages.includes(to.path);
    const loggedIn = localStorage.getItem('token');

    if (authRequired && !loggedIn) {
        // next('/login'); // Uncomment to enforce auth strictly
        next(); // Loose for dev/testing
    } else {
        next();
    }
});

export default router;

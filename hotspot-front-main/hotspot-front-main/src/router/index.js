
import { createRouter, createWebHistory } from 'vue-router';
import LandingPage from '../components/LandingPage.vue';
import SignUpPage from '../components/SignUpPage.vue';
import LoginPage from '../components/LoginPage.vue';
import ForgotPasswordPage from '../components/ForgotPasswordPage.vue';
import ResetPasswordPage from '../components/ResetPasswordPage.vue';
import ProfilePage from '../components/ProfilePage.vue';
import CheckoutPage from '../components/CheckoutPage.vue';
 


const routes = [
  { 
    path: '/', 
    name: 'LandingPage', 
    component: LandingPage, 
    meta: {showFooter: true} 
    
  },
  { 
    path: '/signup', 
    name: 'SignUpPage', 
    component: SignUpPage, 
    meta: {showFooter: false } // Hide Header on SignUp Page
  },
  { 
    path: '/login', 
    name: 'LoginPage', 
    component: LoginPage, 
    meta: {showFooter: false } // Hide Header on Login Page
  },
  { 
    path: '/password', 
    name: 'PasswordPage', 
    component: ForgotPasswordPage, 
    meta: { showFooter: false } 
  },
  { 
    path: '/reset', 
    name: 'ResetPage', 
    component: ResetPasswordPage, 
    meta: {showFooter: false } 
  },
  { 
    path: '/profile', 
    name: 'ProfilePage', 
    component: ProfilePage, 
    meta: {showFooter: false } // Show Header
  },
  { 
    path: '/checkout', 
    name: 'CheckoutPage', 
    component: CheckoutPage,
    // Remove the props passing from route params
    meta: {showFooter: false } // Show Header
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;

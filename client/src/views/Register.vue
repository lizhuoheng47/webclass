<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';

const router = useRouter();
const username = ref('');
const password = ref('');
const captchaCode = ref('');
const captchaImage = ref('');
const captchaKey = ref('');

const loadCaptcha = async () => {
    try {
        const res = await axios.get('/api/auth/captcha');
        captchaImage.value = res.data.imageBase64;
        captchaKey.value = res.data.uuid;
    } catch (e) {
        console.error(e);
    }
};

const handleRegister = async () => {
    try {
        await axios.post('/api/auth/register', {
            username: username.value,
            password: password.value,
            captchaCode: captchaCode.value,
            captchaKey: captchaKey.value
        });
        alert('Registration successful! Please login.');
        router.push('/login');
    } catch (e) {
        alert(e.response?.data?.message || 'Registration failed');
        loadCaptcha();
    }
};

onMounted(loadCaptcha);
</script>

<template>
  <div class="auth-container">
    <div class="auth-box glass-panel">
        <h2>New Access ID</h2>
        <div class="form-group">
            <label>Username</label>
            <input v-model="username" type="text" />
        </div>
        <div class="form-group">
            <label>Password</label>
            <input v-model="password" type="password" />
        </div>
        <div class="form-group captcha-group">
            <input v-model="captchaCode" placeholder="Enter Code" />
            <img :src="captchaImage" @click="loadCaptcha" title="Click to refresh" />
        </div>
        <button class="btn-primary full-width" @click="handleRegister">Create Account</button>
        <p class="link" @click="router.push('/login')">Back to Login</p>
    </div>
  </div>
</template>

<style scoped>
/* Reuse styles from Login.vue in global css or copied here */
.auth-container { height: 100vh; display: flex; justify-content: center; align-items: center; }
.auth-box { width: 400px; padding: 40px; }
.full-width { width: 100%; margin-top: 20px; }
.captcha-group { display: flex; gap: 10px; }
.captcha-group img { height: 38px; cursor: pointer; border-radius: 4px; }
.link { text-align: center; margin-top: 10px; cursor: pointer; color: var(--text-muted); font-size: 0.9rem; }
.form-group { margin-bottom: 15px; }
label { display: block; margin-bottom: 5px; color: var(--text-muted); }
</style>

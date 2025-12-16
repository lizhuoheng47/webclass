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

const handleLogin = async () => {
    try {
        const res = await axios.post('/api/auth/login', {
            username: username.value,
            password: password.value,
            captchaCode: captchaCode.value,
            captchaKey: captchaKey.value
        });
        localStorage.setItem('token', res.data.token);
        router.push('/dashboard');
    } catch (e) {
        alert(e.response?.data?.message || '登录失败');
        loadCaptcha(); // Refresh captcha on failure
    }
};

onMounted(loadCaptcha);
</script>

<template>
  <div class="auth-container">
    <div class="auth-box glass-panel">
        <h2>系统登录</h2>
        <div class="form-group">
            <label>用户名</label>
            <input v-model="username" type="text" />
        </div>
        <div class="form-group">
            <label>密码</label>
            <input v-model="password" type="password" />
        </div>
        <div class="form-group captcha-group">
            <input v-model="captchaCode" placeholder="输入验证码" />
            <img :src="captchaImage" @click="loadCaptcha" title="点击刷新" />
        </div>
        <button class="btn-primary full-width" @click="handleLogin">进入看板</button>
        <div class="links">
            <p class="link" @click="router.push('/register')">没有账号？去注册</p>
            <p class="link" @click="router.push('/forgot-password')">忘记密码？</p>
        </div>
    </div>
  </div>
</template>

<style scoped>
.auth-container {
    height: 100vh;
    display: flex;
    justify-content: center;
    align-items: center;
}
.auth-box {
    width: 400px;
    padding: 40px;
}
.full-width { width: 100%; margin-top: 20px; }
.captcha-group { display: flex; gap: 10px; }
.captcha-group img { height: 38px; cursor: pointer; border-radius: 4px; }
.links { display: flex; justify-content: space-between; margin-top: 15px; }
.link { cursor: pointer; color: var(--text-muted); font-size: 0.9rem; transition: color 0.2s; }
.link:hover { color: var(--primary); }
.form-group { margin-bottom: 15px; }
label { display: block; margin-bottom: 5px; color: var(--text-muted); }
</style>

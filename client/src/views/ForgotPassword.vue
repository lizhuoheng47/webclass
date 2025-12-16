<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';

const router = useRouter();
const step = ref(1);
const form = ref({
    username: '',
    token: '',
    newPassword: ''
});

const handleStep1 = async () => {
    try {
        // Request token (mock)
        const res = await axios.post('/api/auth/forgot-password', { username: form.value.username });
        alert(`演示模式：您的重置码是 ${res.data.token}`);
        step.value = 2;
    } catch (e) {
        alert(e.response?.data?.message || '用户不存在');
    }
};

const handleStep2 = async () => {
    try {
        await axios.post('/api/auth/reset-password', form.value);
        alert('密码重置成功！请登录。');
        router.push('/login');
    } catch (e) {
        alert(e.response?.data?.message || '重置失败');
    }
};
</script>

<template>
  <div class="auth-container">
    <div class="auth-box glass-panel">
        <h2>找回密码</h2>
        
        <div v-if="step === 1">
            <p class="hint">输入您的用户名，我们将为您生成重置码。</p>
            <div class="form-group">
                <label>用户名</label>
                <input v-model="form.username" type="text" placeholder="您的账号" />
            </div>
            <button class="btn-primary full-width" @click="handleStep1">获取重置码</button>
        </div>

        <div v-if="step === 2">
            <p class="hint">重置码已（模拟）发送，请输入。</p>
            <div class="form-group">
                <label>重置码</label>
                <input v-model="form.token" type="text" placeholder="Check alert box" />
            </div>
            <div class="form-group">
                <label>新密码</label>
                <input v-model="form.newPassword" type="password" />
            </div>
            <button class="btn-primary full-width" @click="handleStep2">重置密码</button>
        </div>
        
        <p class="link" @click="router.push('/login')">返回登录</p>
    </div>
  </div>
</template>

<style scoped>
.auth-container { height: 100vh; display: flex; justify-content: center; align-items: center; }
.auth-box { width: 400px; padding: 40px; }
.full-width { width: 100%; margin-top: 20px; }
.link { text-align: center; margin-top: 15px; cursor: pointer; color: var(--primary); font-size: 0.9rem; }
.hint { color: var(--text-muted); font-size: 0.9rem; margin-bottom: 20px; }
.form-group { margin-bottom: 15px; }
label { display: block; margin-bottom: 5px; color: var(--text-muted); }
</style>

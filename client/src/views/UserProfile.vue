<script setup>
import Layout from '../components/Layout.vue';
import { ref, onMounted } from 'vue';
import axios from 'axios';

const activeTab = ref('profile'); // profile, security
const user = ref({});
const editForm = ref({ username: '' });
const passwordForm = ref({ password: '', confirm: '' });

const loadUser = async () => {
    try {
        const token = localStorage.getItem('token');
        const res = await axios.get('/api/user/me', {
            headers: { Authorization: `Bearer ${token}` }
        });
        user.value = res.data;
        editForm.value.username = res.data.username;
    } catch (e) {
        console.error(e);
    }
};

const formatDate = (dateString) => {
    if (!dateString) return '';
    const date = new Date(dateString);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
};

const updateProfile = async () => {
    try {
        const token = localStorage.getItem('token');
        await axios.put('/api/user/profile', editForm.value, {
            headers: { Authorization: `Bearer ${token}` }
        });
        alert('用户名修改成功！');
        loadUser();
    } catch (e) {
        alert('修改失败');
    }
};

const updatePassword = async () => {
    if (passwordForm.value.password !== passwordForm.value.confirm) {
        alert('两次密码输入不一致');
        return;
    }
    try {
        const token = localStorage.getItem('token');
        await axios.put('/api/user/password', { password: passwordForm.value.password }, {
            headers: { Authorization: `Bearer ${token}` }
        });
        alert('密码修改成功，请重新登录！');
        localStorage.removeItem('token');
        window.location.href = '/login';
    } catch (e) {
        alert('修改失败');
    }
};

const triggerAvatarUpload = () => {
    const input = document.createElement('input');
    input.type = 'file';
    input.accept = 'image/*';
    input.onchange = (e) => {
        const file = e.target.files[0];
        if (!file) return;
        
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = async () => {
            try {
                const token = localStorage.getItem('token');
                // Use Base64 string as avatar URL (For demo simplicity)
                await axios.post('/api/user/avatar', { avatarUrl: reader.result }, {
                    headers: { Authorization: `Bearer ${token}` }
                });
                alert('头像更新成功！');
                loadUser();
            } catch(e) {
                alert('上传失败');
            }
        };
    };
    input.click();
};

onMounted(loadUser);
</script>

<template>
  <Layout>
    <div class="profile-container">
        <div class="profile-header glass-panel">
            <div class="avatar-wrapper" @click="triggerAvatarUpload">
                <img :src="user.avatar" class="avatar-xl" />
                <div class="avatar-overlay">更换</div>
            </div>
            <div class="header-info">
                <h2>{{ user.username }}</h2>
                <p class="uid">UID: {{ user.id }} | 注册: {{ formatDate(user.createdAt) }}</p>
            </div>
        </div>

        <div class="profile-body glass-panel">
            <div class="tabs">
                <div class="tab" :class="{active: activeTab === 'profile'}" @click="activeTab = 'profile'">基本资料</div>
                <div class="tab" :class="{active: activeTab === 'security'}" @click="activeTab = 'security'">安全设置</div>
            </div>

            <div v-if="activeTab === 'profile'" class="tab-content">
                <div class="form-group">
                    <label>用户名</label>
                    <input v-model="editForm.username" type="text" />
                </div>
                <button class="btn-primary" @click="updateProfile">保存修改</button>
            </div>

            <div v-if="activeTab === 'security'" class="tab-content">
                <div class="form-group">
                    <label>新密码</label>
                    <input v-model="passwordForm.password" type="password" />
                </div>
                <div class="form-group">
                    <label>确认密码</label>
                    <input v-model="passwordForm.confirm" type="password" />
                </div>
                <button class="btn-primary danger" @click="updatePassword">修改密码</button>
            </div>
        </div>
    </div>
  </Layout>
</template>

<style scoped>
.profile-container { max-width: 800px; margin: 0 auto; display: flex; flex-direction: column; gap: 20px; }
.profile-header { display: flex; align-items: center; gap: 30px; padding: 40px; border-radius: 20px; }
.avatar-wrapper { position: relative; cursor: pointer; border-radius: 50%; overflow: hidden; width: 100px; height: 100px; }
.avatar-xl { width: 100px; height: 100px; border-radius: 50%; object-fit: cover; }
.avatar-overlay { position: absolute; top: 0; left: 0; width: 100px; height: 100px; background: rgba(0,0,0,0.5); color: white; display: flex; align-items: center; justify-content: center; opacity: 0; transition: opacity 0.3s; font-size: 0.9rem; border-radius: 50%; }
.avatar-wrapper:hover .avatar-overlay { opacity: 1; }
.header-info h2 { font-size: 2rem; margin: 0 0 10px 0; }
.uid { color: var(--text-muted); margin: 0; }

.profile-body { padding: 0; border-radius: 20px; overflow: hidden; min-height: 400px; }
.tabs { display: flex; border-bottom: 1px solid rgba(255,255,255,0.1); }
.tab { padding: 20px 30px; cursor: pointer; color: var(--text-muted); transition: all 0.3s; }
.tab:hover { color: white; background: rgba(255,255,255,0.05); }
.tab.active { color: #00f2ea; border-bottom: 2px solid #00f2ea; background: linear-gradient(to top, rgba(0, 242, 234, 0.1), transparent); }

.tab-content { padding: 40px; }
.form-group { margin-bottom: 20px; max-width: 400px; }
label { display: block; margin-bottom: 8px; color: var(--text-muted); }
.btn-primary.danger { background: #ff4757; color: white; border: none; }
.btn-primary.danger:hover { background: #ff6b81; }
</style>

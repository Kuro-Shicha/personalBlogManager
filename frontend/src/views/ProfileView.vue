<script setup>
import {reactive, ref} from "vue";
import {api} from "../api/blog.js";
import {useAuthStore} from "../stores/auth.js";
const auth = useAuthStore()
const notice = ref('')
const message=ref('')
const profile = reactive({
  nickname: '',
  avatar: '',
  intro: ''
})
const passwordForm = reactive({
  oldPassword: '',
  newPassword: ''
})
async function saveProfile() {
  const updatedUser = await api.updateProfile(profile)
  auth.setSession({
    token: auth.state.token,
    user: updatedUser
  })
  notice.value = '个人资料已更新'
  bootstrap()
}

async function changePassword() {
  try{
    await api.updatePassword(passwordForm)
    message.value = '密码修改成功!\n新密码：'+passwordForm.oldPassword
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
  }
  catch(error){
    message.value=error.message
  }
}

</script>

<template>
  <section class="dashboard-grid">
    <div class="panel">
      <h2 class="section-title">个人中心</h2>
      <div class="form-grid">
        <div class="field">
          <label >昵称 </label>
          <input v-model="profile.nickname" class="input" :placeholder="auth.state.user?.nickname">
        </div>
<!--        <div class="field">-->
<!--          <label>头像地址</label>-->
<!--          <input v-model="profile.avatar" class="input" placeholder="/uploads/xxx.png" />-->
<!--        </div>-->
<!--        <div class="field">-->
<!--          <label>个人简介</label>-->
<!--          <textarea v-model="profile.intro" class="textarea"></textarea>-->
<!--        </div>-->
        <button class="btn btn-primary" @click="saveProfile">保存资料</button>
      </div>
    </div>

    <div class="panel">
      <h2 class="section-title">密码安全</h2>
      <div class="form-grid">
        <p v-if="message" class="muted" style="margin-top: 14px">{{ message }}</p>
        <div class="field">
          <label>旧密码</label>
          <input v-model="passwordForm.oldPassword" type="password" class="input" />
        </div>
        <div class="field">
          <label>新密码</label>
          <input v-model="passwordForm.newPassword" type="password" class="input" />
        </div>
        <button class="btn btn-primary" @click="changePassword">修改密码</button>
      </div>
    </div>
  </section>
</template>

<style scoped>

</style>
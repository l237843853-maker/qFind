// src/store/user.js
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
    const userInfo = ref({})    //使用ref定义的一个响应式对象，存储用户的信息

    const setUserInfo = (data) => {
        userInfo.value = data
        localStorage.setItem('userInfo', JSON.stringify(data))   //持久化处理，保证刷新页面也不会信息丢失   
    }

    const removeUserInfo = () => {
        userInfo.value = {}
        localStorage.removeItem('userInfo')  //退出登录
    }
   

    return { userInfo, setUserInfo, removeUserInfo }
}, { persist: true })
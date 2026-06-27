import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { userApi } from '@/api/user.js'

export const useUserStore = defineStore('user', () => {
	// ---- state ----
	const token = ref('')
	const userInfo = ref({})

	// ---- getters ----
	const isLogin = computed(() => !!token.value)

	// ---- actions ----
	function initFromStorage() {
		const savedToken = uni.getStorageSync('token')
		const savedUserInfo = uni.getStorageSync('userInfo')
		if (savedToken) {
			token.value = savedToken
		}
		if (savedUserInfo) {
			try {
				userInfo.value = JSON.parse(savedUserInfo)
			} catch (e) {
				userInfo.value = savedUserInfo
			}
		}
	}

	async function login(username, password) {
		try {
			const res = await userApi.login({ username, password })
			const { data } = res
			token.value = data.token || ''
			userInfo.value = data.userInfo || data.user || {}
			uni.setStorageSync('token', token.value)
			uni.setStorageSync('userInfo', JSON.stringify(userInfo.value))
			return data
		} catch (err) {
			uni.showToast({ title: err.message || '登录失败', icon: 'none' })
			throw err
		}
	}

	async function register(data) {
		try {
			const res = await userApi.register(data)
			return res.data
		} catch (err) {
			uni.showToast({ title: err.message || '注册失败', icon: 'none' })
			throw err
		}
	}

	async function getInfo() {
		try {
			const res = await userApi.getInfo()
			const { data } = res
			userInfo.value = data
			uni.setStorageSync('userInfo', JSON.stringify(data))
			return data
		} catch (err) {
			uni.showToast({ title: err.message || '获取用户信息失败', icon: 'none' })
			throw err
		}
	}

	function logout() {
		token.value = ''
		userInfo.value = {}
		uni.removeStorageSync('token')
		uni.removeStorageSync('userInfo')
	}

	return {
		token,
		userInfo,
		isLogin,
		initFromStorage,
		login,
		register,
		getInfo,
		logout
	}
})

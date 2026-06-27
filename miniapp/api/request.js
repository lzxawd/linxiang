/**
 * 统一请求封装
 * 自动携带Token，统一响应拦截和错误处理
 */

const BASE_URL = 'http://192.168.56.1:8080'

// 请求拦截 - 可配置的请求
function request(options) {
	return new Promise((resolve, reject) => {
		// 获取 token
		const token = uni.getStorageSync('token')

		// 构建 header
		const header = {
			'Content-Type': 'application/json',
			...options.header
		}

		if (token) {
			header['Authorization'] = `Bearer ${token}`
		}

		uni.request({
			url: BASE_URL + options.url,
			method: options.method || 'GET',
			data: options.data || {},
			header,
			success(res) {
				const { statusCode, data } = res
				if (statusCode === 200 && data.code === 200) {
					resolve(data)
				} else if (statusCode === 401) {
					// Token 过期，清除登录态
					uni.removeStorageSync('token')
					uni.removeStorageSync('userInfo')
					uni.reLaunch({ url: '/pages/login/login' })
					reject(new Error('登录已过期，请重新登录'))
				} else {
					const msg = data.message || '请求失败'
					uni.showToast({ title: msg, icon: 'none' })
					reject(new Error(msg))
				}
			},
			fail(err) {
				uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' })
				reject(err)
			}
		})
	})
}

// 上传文件
function uploadFile(options) {
	return new Promise((resolve, reject) => {
		const token = uni.getStorageSync('token')
		const header = {}
		if (token) {
			header['Authorization'] = `Bearer ${token}`
		}

		uni.uploadFile({
			url: BASE_URL + options.url,
			filePath: options.filePath,
			name: options.name || 'file',
			header,
			success(res) {
				try {
					const data = JSON.parse(res.data)
					if (res.statusCode === 200 && data.code === 200) {
						resolve(data)
					} else {
						const msg = data.message || '上传失败'
						uni.showToast({ title: msg, icon: 'none' })
						reject(new Error(msg))
					}
				} catch (e) {
					reject(new Error('解析响应失败'))
				}
			},
			fail(err) {
				uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' })
				reject(err)
			}
		})
	})
}

export { request, uploadFile, BASE_URL }

import { request } from './request'

/**
 * 用户相关API
 */
export const userApi = {
	// 注册
	register(data) {
		return request({
			url: '/api/user/register',
			method: 'POST',
			data
		})
	},

	// 登录
	login(data) {
		return request({
			url: '/api/user/login',
			method: 'POST',
			data
		})
	},

	// 获取当前用户信息
	getInfo() {
		return request({
			url: '/api/user/info',
			method: 'GET'
		})
	},

	// 修改个人信息
	updateInfo(data) {
		return request({
			url: '/api/user/info',
			method: 'PUT',
			data
		})
	},

	// 修改密码
	updatePassword(data) {
		return request({
			url: '/api/user/password',
			method: 'PUT',
			data
		})
	},

	// 获取信用积分明细
	getCreditLogs() {
		return request({
			url: '/api/user/credit',
			method: 'GET'
		})
	}
}

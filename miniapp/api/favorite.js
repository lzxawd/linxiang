import { request } from './request'

/**
 * 收藏相关API
 */
export const favoriteApi = {
	// 添加收藏
	add(itemId) {
		return request({
			url: `/api/favorite/${itemId}`,
			method: 'POST'
		})
	},

	// 取消收藏
	remove(itemId) {
		return request({
			url: `/api/favorite/${itemId}`,
			method: 'DELETE'
		})
	},

	// 获取收藏列表
	getList() {
		return request({
			url: '/api/favorite',
			method: 'GET'
		})
	}
}

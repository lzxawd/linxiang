import { request } from './request'

/**
 * 评论相关API
 */
export const commentApi = {
	// 添加评论
	add(data) {
		return request({
			url: '/api/comment',
			method: 'POST',
			data
		})
	},

	// 获取物品评论
	getItemComments(itemId) {
		return request({
			url: `/api/comment/item/${itemId}`,
			method: 'GET'
		})
	}
}

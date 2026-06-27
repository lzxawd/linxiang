import { request } from './request'

/**
 * 消息相关API
 */
export const messageApi = {
	// 获取消息列表
	getList(params) {
		return request({
			url: '/api/message',
			method: 'GET',
			data: params
		})
	},

	// 标记单条已读
	markAsRead(id) {
		return request({
			url: `/api/message/${id}/read`,
			method: 'PUT'
		})
	},

	// 全部标记已读
	markAllAsRead() {
		return request({
			url: '/api/message/read-all',
			method: 'PUT'
		})
	}
}

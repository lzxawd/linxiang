import { request } from './request'

/**
 * 聊天消息相关API
 */
export const chatApi = {
	// 发送消息
	send(data) {
		return request({
			url: '/api/chat/send',
			method: 'POST',
			data
		})
	},

	// 获取聊天记录
	getMessages(orderId, params = {}) {
		return request({
			url: `/api/chat/${orderId}`,
			method: 'GET',
			data: params
		})
	},

	// 获取对话列表
	getConversations() {
		return request({
			url: '/api/chat/conversations',
			method: 'GET'
		})
	},

	// 获取未读消息总数
	getUnreadCount() {
		return request({
			url: '/api/chat/unread-count',
			method: 'GET'
		})
	}
}

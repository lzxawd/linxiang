import { request } from './request'

/**
 * 借用订单相关API
 */
export const orderApi = {
	// 申请借用
	apply(itemId) {
		return request({
			url: '/api/order/apply',
			method: 'POST',
			data: { itemId }
		})
	},

	// 我的借用
	myOrders(params) {
		return request({
			url: '/api/order/my',
			method: 'GET',
			data: params
		})
	},

	// 我的发布订单（收到借用的申请）
	myPublishOrders(params) {
		return request({
			url: '/api/order/my-publish',
			method: 'GET',
			data: params
		})
	},

	// 取消申请
	cancel(id) {
		return request({
			url: `/api/order/${id}/cancel`,
			method: 'PUT'
		})
	},

	// 同意申请
	agree(id) {
		return request({
			url: `/api/order/${id}/agree`,
			method: 'PUT'
		})
	},

	// 拒绝申请
	reject(id) {
		return request({
			url: `/api/order/${id}/reject`,
			method: 'PUT'
		})
	},

	// 确认归还
	confirmReturn(id) {
		return request({
			url: `/api/order/${id}/return`,
			method: 'PUT'
		})
	}
}

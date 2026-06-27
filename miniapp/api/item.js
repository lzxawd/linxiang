import { request, uploadFile } from './request'

/**
 * 物品相关API
 */
export const itemApi = {
	// 首页推荐
	home() {
		return request({
			url: '/api/item/home',
			method: 'GET'
		})
	},

	// 物品列表（支持分类筛选）
	list(params) {
		return request({
			url: '/api/item/list',
			method: 'GET',
			data: params
		})
	},

	// 搜索物品
	search(params) {
		return request({
			url: '/api/item/search',
			method: 'GET',
			data: params
		})
	},

	// 物品详情
	detail(id) {
		return request({
			url: `/api/item/${id}`,
			method: 'GET'
		})
	},

	// 发布物品
	publish(data) {
		return request({
			url: '/api/item',
			method: 'POST',
			data
		})
	},

	// 上传图片
	upload(filePath) {
		return uploadFile({
			url: '/api/item/upload',
			filePath,
			name: 'file'
		})
	},

	// 我的发布
	myPublish(params) {
		return request({
			url: '/api/item/my-publish',
			method: 'GET',
			data: params
		})
	},

	// 修改物品
	updateItem(id, data) {
		return request({
			url: `/api/item/${id}`,
			method: 'PUT',
			data
		})
	},

	// 下架物品
	offShelf(id) {
		return request({
			url: `/api/item/${id}/off`,
			method: 'PUT'
		})
	}
}

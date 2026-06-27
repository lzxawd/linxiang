import { defineStore } from 'pinia'
import { ref } from 'vue'
import { itemApi } from '@/api/item.js'
import { BASE_URL } from '@/api/request.js'

// 分类ID → 名称/图标映射
const CATEGORY_MAP = {
  1: { name: '工具设备', icon: '🔧' },
  2: { name: '电子产品', icon: '💻' },
  3: { name: '运动器材', icon: '⚽' },
  4: { name: '露营装备', icon: '🏕️' },
  5: { name: '生活用品', icon: '🏠' }
}

// 增强物品数据：补全缺失字段
function enrichItem(item) {
  const cat = CATEGORY_MAP[item.categoryId] || { name: '其他', icon: '📦' }
  // 补全图片URL
  let imageUrl = item.imageUrl || ''
  if (imageUrl && imageUrl.startsWith('/')) {
    imageUrl = BASE_URL + imageUrl
  }
  return {
    ...item,
    categoryName: item.categoryName || cat.name,
    categoryIcon: cat.icon,
    ownerNickname: item.ownerNickname || `用户${item.ownerId}`,
    imageUrl
  }
}

export const useItemStore = defineStore('item', () => {
	// ---- state ----
	const homeItems = ref([])
	const browseList = ref([])
	const browsePage = ref(1)
	const browseTotal = ref(0)
	const loading = ref(false)
	const activeCategoryId = ref(null)

	// ---- actions ----
	async function fetchHome() {
		try {
			loading.value = true
			const res = await itemApi.home()
			homeItems.value = (res.data || []).map(enrichItem)
			return homeItems.value
		} catch (err) {
			uni.showToast({ title: err.message || '加载首页推荐失败', icon: 'none' })
			throw err
		} finally {
			loading.value = false
		}
	}

	async function fetchList(params = {}) {
		try {
			loading.value = true
			const mergedParams = { page: 1, ...params }
			const res = await itemApi.list(mergedParams)
			const items = res.data.list || res.data.records || []
			browseList.value = items.map(enrichItem)
			browsePage.value = 1
			browseTotal.value = res.data.total || 0
			return browseList.value
		} catch (err) {
			uni.showToast({ title: err.message || '加载列表失败', icon: 'none' })
			throw err
		} finally {
			loading.value = false
		}
	}

	async function searchItems(params = {}) {
		try {
			loading.value = true
			const res = await itemApi.search(params)
			const items = res.data.list || res.data.records || []
			browseList.value = items.map(enrichItem)
			browsePage.value = 1
			browseTotal.value = res.data.total || 0
			return browseList.value
		} catch (err) {
			uni.showToast({ title: err.message || '搜索失败', icon: 'none' })
			throw err
		} finally {
			loading.value = false
		}
	}

	async function loadMore(params = {}) {
		const nextPage = browsePage.value + 1
		try {
			loading.value = true
			const mergedParams = { page: nextPage, ...params }
			const res = await itemApi.list(mergedParams)
			const newList = (res.data.list || res.data.records || []).map(enrichItem)
			browseList.value = [...browseList.value, ...newList]
			browsePage.value = nextPage
			browseTotal.value = res.data.total || 0
			return browseList.value
		} catch (err) {
			uni.showToast({ title: err.message || '加载更多失败', icon: 'none' })
			throw err
		} finally {
			loading.value = false
		}
	}

	function setActiveCategory(categoryId) {
		activeCategoryId.value = categoryId
	}

	return {
		homeItems,
		browseList,
		browsePage,
		browseTotal,
		loading,
		activeCategoryId,
		fetchHome,
		fetchList,
		searchItems,
		loadMore,
		setActiveCategory
	}
})

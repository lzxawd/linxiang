<script>
	import { useUserStore } from '@/store/user'

	export default {
		onLaunch: function() {
			console.log('[邻享] App Launch')
			// 初始化用户状态
			const userStore = useUserStore()
			userStore.initFromStorage()
		},
		onShow: function() {
			console.log('[邻享] App Show')
			// 检查登录状态，未登录则跳转登录页
			const pages = getCurrentPages()
			if (pages.length === 0) return
			const currentPage = pages[pages.length - 1]
			const publicPages = ['pages/login/login']
			if (!publicPages.includes(currentPage.route)) {
				const token = uni.getStorageSync('token')
				if (!token) {
					uni.reLaunch({ url: '/pages/login/login' })
				}
			}
		},
		onHide: function() {
			console.log('[邻享] App Hide')
		}
	}
</script>

<style lang="scss">
	/* 全局样式 - 毛玻璃设计风格 */
	@import '@/uni.scss';

	page {
		font-family: $font-stack;
		font-size: 28rpx;
		color: $text-primary;
		background: $page-bg;
		-webkit-font-smoothing: antialiased;
		-moz-osx-font-smoothing: grayscale;
	}

	/* 玻璃效果底层容器 */
	.glass-bg {
		background: $glass-bg;
		backdrop-filter: blur(16px) saturate(180%);
		-webkit-backdrop-filter: blur(16px) saturate(180%);
		border: 1px solid $glass-border-subtle;
	}

	.glass-bg-strong {
		background: $glass-bg-strong;
		backdrop-filter: blur(20px) saturate(180%);
		-webkit-backdrop-filter: blur(20px) saturate(180%);
		border: 1px solid $glass-border;
	}

	.glass-card {
		background: $glass-bg-card;
		backdrop-filter: blur(14px) saturate(160%);
		-webkit-backdrop-filter: blur(14px) saturate(160%);
		border: 1px solid $glass-border-subtle;
		border-radius: $radius-lg;
		box-shadow: $glass-shadow-sm;
	}

	/* 按钮基础 */
	.btn-primary {
		display: block;
		width: 100%;
		padding: 26rpx;
		border-radius: $radius-xl;
		background: linear-gradient(135deg, #5b9de0 0%, #4a8ad5 100%);
		color: #fff;
		font-weight: 600;
		font-size: 30rpx;
		border: none;
		letter-spacing: -0.2px;
		box-shadow: 0 12rpx 44rpx rgba(74, 144, 217, 0.35);
		text-align: center;
		line-height: 1.2;

		&::after {
			border: none;
		}
	}

	.btn-outline {
		display: block;
		width: 100%;
		padding: 24rpx;
		border-radius: $radius-xl;
		background: transparent;
		color: $primary;
		font-weight: 600;
		font-size: 28rpx;
		border: 1.5px solid rgba(74, 144, 217, 0.4);
		text-align: center;
		line-height: 1.2;

		&::after {
			border: none;
		}
	}

	.btn-sm {
		padding: 12rpx 24rpx;
		font-size: 20rpx;
		border-radius: 16rpx;
		font-weight: 600;
		border: none;
		line-height: 1.4;
		display: inline-flex;
		align-items: center;
		justify-content: center;

		&::after {
			border: none;
		}
	}

	.btn-sm-primary {
		background: $primary;
		color: #fff;
	}

	.btn-sm-outline {
		background: transparent;
		border: 1px solid rgba(0, 0, 0, 0.15);
		color: $text-secondary;
	}

	.btn-sm-danger {
		background: transparent;
		border: 1px solid rgba(217, 74, 61, 0.3);
		color: $red-text;
	}

	/* 分割线 */
	.divider {
		height: 1rpx;
		background: rgba(0, 0, 0, 0.06);
		margin: 16rpx 0;
	}

	/* 隐藏滚动条 */
	.hide-scrollbar {
		&::-webkit-scrollbar {
			width: 0;
			height: 0;
		}
	}

	/* 安全区域底部 */
	.safe-bottom {
		padding-bottom: constant(safe-area-inset-bottom);
		padding-bottom: env(safe-area-inset-bottom);
	}
</style>

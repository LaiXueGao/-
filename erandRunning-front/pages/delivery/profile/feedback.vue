<template>
	<view class="container">
		<!-- 自定义导航栏，使用 CSS 手绘箭头确保 100% 可见 -->
		<view class="nav-fixed" :style="{paddingTop: statusBarHeight + 'px'}">
			<view class="nav-line">
				<view class="back-wrap" @click="goBack">
					<view class="custom-back-arrow"></view>
				</view>
				<text class="nav-center-title">提交反馈</text>
				<view class="nav-placeholder"></view>
			</view>
		</view>

		<view class="header" :style="{paddingTop: (statusBarHeight + 50) + 'px'}">
			<text class="title">意见与反馈</text>
			<text class="subtitle">您的每一条建议，都让我们变得更好</text>
		</view>

		<view class="form-container">
			<!-- 反馈类型 -->
			<view class="form-group">
				<text class="label">反馈类型</text>
				<view class="type-tags">
					<view 
						v-for="(type, index) in types" 
						:key="index" 
						class="tag-item"
						:class="{'active': activeType === type}"
						@click="activeType = type"
					>
						{{ type }}
					</view>
				</view>
			</view>

			<!-- 详细说明 -->
			<view class="form-group">
				<text class="label">详细内容</text>
				<textarea 
					class="content-area" 
					placeholder="请详细描述您遇到的问题或建议（不少于10个字）" 
					v-model="content"
					maxlength="300"
				></textarea>
				<text class="count-tip">{{ content.length }}/300</text>
			</view>

			<!-- 图片上传 -->
			<view class="form-group">
				<text class="label">相关图片 (最多3张)</text>
				<view class="image-uploader">
					<view 
						v-for="(img, idx) in images" 
						:key="idx" 
						class="image-item"
					>
						<image :src="img" mode="aspectFill"></image>
						<view class="del-btn" @click="removeImage(idx)">×</view>
					</view>
					<view 
						v-if="images.length < 3" 
						class="add-box" 
						@click="chooseImage"
					>
						<text class="plus">+</text>
					</view>
				</view>
			</view>
		</view>

		<button class="submit-btn" :disabled="isSubmitting" @click="submit">
			{{ isSubmitting ? '提交中...' : '提交反馈' }}
		</button>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				statusBarHeight: 0,
				types: ['系统建议', '订单相关', '收益结算', '软件闪退', '其他'],
				activeType: '系统建议',
				content: '',
				images: [],
				isSubmitting: false
			}
		},
		created() {
			const info = uni.getSystemInfoSync();
			this.statusBarHeight = info.statusBarHeight || 0;
		},
		methods: {
			goBack() {
				uni.navigateBack();
			},
			chooseImage() {
				uni.chooseImage({
					count: 3 - this.images.length,
					success: (res) => {
						this.images = [...this.images, ...res.tempFilePaths];
					}
				});
			},
			removeImage(index) {
				this.images.splice(index, 1);
			},
			submit() {
				if (this.content.length < 10) {
					return uni.showToast({ title: '反馈内容太简短啦', icon: 'none' });
				}
				this.isSubmitting = true;
				// 模拟 API 调用
				setTimeout(() => {
					this.isSubmitting = false;
					uni.showToast({ title: '反馈成功，感谢您的建议！' });
					setTimeout(() => {
						uni.navigateBack();
					}, 1500);
				}, 1500);
			}
		}
	}
</script>

<style scoped>
	.container {
		min-height: 100vh;
		background: #FFFFFF;
		padding-bottom: 50px;
	}

	/* --- 统一导航样式 --- */
	.nav-fixed {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		z-index: 9999;
		background: #FF6B35; /* 固定背景色防止滚动时消失 */
	}

	.nav-line {
		height: 44px;
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 0 16px;
	}

	.back-wrap {
		width: 40px;
		height: 44px;
		display: flex;
		align-items: center;
	}

	.custom-back-arrow {
		width: 10px;
		height: 10px;
		border-left: 2px solid #FFFFFF;
		border-bottom: 2px solid #FFFFFF;
		transform: rotate(45deg);
	}

	.nav-center-title {
		color: #FFFFFF;
		font-size: 16px;
		font-weight: 600;
	}

	.nav-placeholder {
		width: 40px;
	}

	.header {
		padding: 30px 20px;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
	}

	.title {
		font-size: 22px;
		font-weight: 700;
		display: block;
		margin-bottom: 6px;
	}

	.subtitle {
		font-size: 13px;
		opacity: 0.8;
	}

	.form-container {
		padding: 20px;
	}

	.form-group {
		margin-bottom: 24px;
	}

	.label {
		font-size: 15px;
		font-weight: 600;
		color: #333333;
		margin-bottom: 12px;
		display: block;
	}

	.type-tags {
		display: flex;
		flex-wrap: wrap;
		gap: 10px;
	}

	.tag-item {
		padding: 8px 16px;
		background: #F3F4F6;
		border-radius: 20px;
		font-size: 13px;
		color: #6B7280;
		transition: all 0.2s;
	}

	.tag-item.active {
		background: #FF6B35;
		color: #FFFFFF;
	}

	.content-area {
		width: 100%;
		height: 120px;
		background: #F9FAFB;
		border-radius: 12px;
		padding: 12px;
		font-size: 14px;
		box-sizing: border-box;
		border: 1px solid #F1F5F9;
	}

	.count-tip {
		text-align: right;
		font-size: 11px;
		color: #9CA3AF;
		margin-top: 6px;
	}

	.image-uploader {
		display: flex;
		gap: 12px;
		flex-wrap: wrap;
	}

	.image-item {
		width: 80px;
		height: 80px;
		border-radius: 10px;
		position: relative;
	}

	.image-item image {
		width: 100%;
		height: 100%;
		border-radius: 10px;
	}

	.del-btn {
		position: absolute;
		top: -6px;
		right: -6px;
		width: 18px;
		height: 18px;
		background: #EF4444;
		color: #FFFFFF;
		border-radius: 50%;
		text-align: center;
		line-height: 16px;
		font-size: 14px;
	}

	.add-box {
		width: 80px;
		height: 80px;
		background: #F9FAFB;
		border: 1px dashed #D1D5DB;
		border-radius: 10px;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.plus {
		font-size: 30px;
		color: #9CA3AF;
	}

	.submit-btn {
		margin: 20px;
		height: 48px;
		line-height: 48px;
		background: #FF6B35;
		color: #FFFFFF;
		border-radius: 24px;
		font-size: 16px;
		font-weight: 600;
		border: none;
	}

	.submit-btn[disabled] {
		background: #FED7AA;
	}
</style>

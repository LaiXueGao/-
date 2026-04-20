<template>
	<view class="page-root">
		<!-- 强力定制导航栏 -->
		<view class="header-nav" :style="{ paddingTop: statusBarHeight + 'px', backgroundColor: '#FF6B35' }">
			<view class="nav-content">
				<view class="back-area" @tap="handleBack">
					<text class="back-text">〈</text>
				</view>
				<text class="nav-title">异常报备</text>
				<view class="nav-extra"></view>
			</view>
		</view>

		<!-- 页面主体内容 -->
		<scroll-view scroll-y class="main-content" :style="{ paddingTop: (statusBarHeight + 44) + 'px' }">
			<view class="form-body">
				<!-- 投诉对象 -->
				<view class="card">
					<view class="card-title">投诉对象</view>
					<view class="selector-grid">
						<view 
							class="selector-item" 
							:class="{ active: formData.targetType === 'merchant' }"
							@click="selectTargetType('merchant')"
						>商家</view>
						<view 
							class="selector-item" 
							:class="{ active: formData.targetType === 'delivery' }"
							@click="selectTargetType('delivery')"
						>配送员</view>
					</view>
				</view>

				<!-- 选择详情 -->
				<view class="card" v-if="formData.targetType">
					<view class="card-title">{{ formData.targetType === 'merchant' ? '选择商家' : '选择配送员' }}</view>
					<view class="picker-row" @click="showTargetSelector">
						<text :class="formData.targetName ? 'value' : 'placeholder'">
							{{ formData.targetName || '请点击选择' }}
						</text>
						<text class="arrow-icon">></text>
					</view>
				</view>

				<!-- 投诉类型 -->
				<view class="card">
					<view class="card-title">投诉类型</view>
					<view class="picker-row" @click="showTypeSelector">
						<text :class="formData.complaintType ? 'value' : 'placeholder'">
							{{ formData.complaintType || '请选择投诉类型' }}
						</text>
						<text class="arrow-icon">></text>
					</view>
				</view>

				<!-- 投诉标题 -->
				<view class="card">
					<view class="card-title">投诉标题</view>
					<input class="input-field" v-model="formData.title" placeholder="请输入简要标题" />
				</view>

				<!-- 详细内容 -->
				<view class="card">
					<view class="card-title">详细说明</view>
					<textarea 
						class="text-area" 
						v-model="formData.description" 
						placeholder="请详细描述您遇到的问题..."
						maxlength="500"
					></textarea>
				</view>

				<!-- 提交按钮 -->
				<button class="submit-btn" @click="doSubmit">提交报备</button>
			</view>
			<view class="bottom-safe"></view>
		</scroll-view>

		<!-- 简单弹窗模拟 -->
		<uni-popup ref="selectorPopup" type="bottom">
			<view class="popup-box">
				<view class="popup-header">请选择</view>
				<view class="popup-list">
					<view 
						v-for="(item, index) in currentList" 
						:key="index" 
						class="list-item"
						@click="confirmSelection(item)"
					>
						{{ item.name }}
					</view>
				</view>
			</view>
		</uni-popup>
	</view>
</template>

<script>
export default {
	data() {
		return {
			statusBarHeight: 20,
			formData: {
				targetType: '',
				targetId: '',
				targetName: '',
				complaintType: '',
				title: '',
				description: ''
			},
			currentList: []
		}
	},
	onLoad() {
		const sys = uni.getSystemInfoSync();
		this.statusBarHeight = sys.statusBarHeight || 20;
	},
	methods: {
		handleBack() {
			const pages = getCurrentPages();
			if (pages.length > 1) {
				uni.navigateBack();
			} else {
				uni.reLaunch({ url: '/pages/user/profile/index' });
			}
		},
		selectTargetType(type) {
			this.formData.targetType = type;
			this.formData.targetName = '';
		},
		showTargetSelector() {
			this.currentList = this.formData.targetType === 'merchant' 
				? [{name: '校园超市'}, {name: '一号食堂'}, {name: '校外书店'}]
				: [{name: '配送员A'}, {name: '配送员B'}];
			this.$refs.selectorPopup.open();
		},
		showTypeSelector() {
			this.currentList = [{name: '服务态度差'}, {name: '配送延迟'}, {name: '物品损坏'}, {name: '其他'}];
			this.$refs.selectorPopup.open();
		},
		confirmSelection(item) {
			if (this.currentList.length > 4) { // 简单区分是哪种列表
				this.formData.targetName = item.name;
			} else {
				this.formData.complaintType = item.name;
			}
			this.$refs.selectorPopup.close();
		},
		doSubmit() {
			if (!this.formData.title) return uni.showToast({title: '请填完表单', icon: 'none'});
			uni.showLoading({ title: '提交中' });
			setTimeout(() => {
				uni.hideLoading();
				uni.showToast({ title: '提交成功' });
				setTimeout(() => this.handleBack(), 1500);
			}, 1000);
		}
	}
}
</script>

<style scoped>
.page-root {
	width: 100vw;
	height: 100vh;
	background-color: #F5F7FA;
	display: flex;
	flex-direction: column;
}

.header-nav {
	position: fixed;
	top: 0;
	left: 0;
	width: 100%;
	z-index: 9999;
}

.nav-content {
	height: 44px;
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.back-area {
	width: 50px;
	height: 44px;
	display: flex;
	align-items: center;
	justify-content: center;
}

.back-text {
	color: #FFFFFF;
	font-size: 24px;
	font-weight: bold;
}

.nav-title {
	color: #FFFFFF;
	font-size: 18px;
	font-weight: 600;
}

.nav-extra {
	width: 50px;
}

.main-content {
	flex: 1;
}

.form-body {
	padding: 15px;
}

.card {
	background-color: #FFFFFF;
	border-radius: 12px;
	padding: 15px;
	margin-bottom: 15px;
	box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.card-title {
	font-size: 16px;
	font-weight: bold;
	color: #333;
	margin-bottom: 12px;
}

.selector-grid {
	display: flex;
	gap: 15px;
}

.selector-item {
	flex: 1;
	height: 40px;
	display: flex;
	align-items: center;
	justify-content: center;
	border: 1px solid #DCDFE6;
	border-radius: 8px;
	color: #606266;
	font-size: 14px;
}

.selector-item.active {
	background-color: #FF6B35;
	color: #FFFFFF;
	border-color: #FF6B35;
}

.picker-row {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 10px 0;
}

.placeholder { color: #C0C4CC; }
.value { color: #303133; }

.input-field {
	height: 40px;
	border-bottom: 1px solid #EBEEF5;
	font-size: 14px;
}

.text-area {
	width: 100%;
	height: 100px;
	font-size: 14px;
	background-color: #F9FAFB;
	padding: 10px;
	border-radius: 8px;
	box-sizing: border-box;
}

.submit-btn {
	margin-top: 30px;
	background-color: #FF6B35;
	color: #FFFFFF;
	border-radius: 25px;
	height: 50px;
	line-height: 50px;
	font-weight: bold;
}

.popup-box {
	background-color: #FFFFFF;
	border-radius: 16px 16px 0 0;
	padding: 20px;
}

.popup-header {
	text-align: center;
	font-weight: bold;
	margin-bottom: 20px;
}

.list-item {
	padding: 15px;
	text-align: center;
	border-bottom: 1px solid #F2F6FC;
}

.bottom-safe {
	height: 40px;
}
</style>
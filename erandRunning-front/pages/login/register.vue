<template>
	<view class="container">
		<view class="header">
			<text class="title">注册新账号</text>
		</view>
		
		<view class="form-box">
			<view class="input-item">
				<text class="icon">📱</text>
				<input class="input" type="number" v-model="form.phone" placeholder="手机号" maxlength="11" />
			</view>
			<view class="input-item">
				<text class="icon">👤</text>
				<input class="input" type="text" v-model="form.nickname" placeholder="昵称 (可选)" maxlength="20" />
			</view>
			<view class="input-item code-item">
				<text class="icon">📩</text>
				<input class="input" type="number" v-model="form.code" placeholder="验证码" maxlength="6" />
				<button class="code-btn" :disabled="counting" @click="sendCode">
					{{ counting ? count + 's' : '获取验证码' }}
				</button>
			</view>
			
			<button class="submit-btn" @click="handleRegister" :loading="loading">立即注册</button>
			
			<view class="links">
				<text class="link" @click="goBack">已有账号？返回登录</text>
			</view>
		</view>
	</view>
</template>

<script>
	import authApi from '@/api/auth.js'
	
	export default {
		data() {
			return {
				loading: false,
				counting: false,
				count: 60,
				form: {
					phone: '',
					nickname: '',
					code: ''
				}
			}
		},
		methods: {
			goBack() {
				uni.navigateBack();
			},
			sendCode() {
				if (!/^1[3-9]\d{9}$/.test(this.form.phone)) {
					return uni.showToast({ title: '请输入正确的手机号', icon: 'none' });
				}
				this.counting = true;
				uni.showToast({ title: '验证码已发送 (123456)', icon: 'none' });
				let timer = setInterval(() => {
					this.count--;
					if (this.count <= 0) {
						clearInterval(timer);
						this.counting = false;
						this.count = 60;
					}
				}, 1000);
			},
			handleRegister() {
				if (!this.form.phone || this.form.phone.length !== 11) {
					uni.showToast({ title: '请输入正确的手机号', icon: 'none' });
					return;
				}
				if (!this.form.code || this.form.code !== '123456') {
					uni.showToast({ title: '验证码错误', icon: 'none' });
					return;
				}
				
				this.loading = true;
				
				// 调用注册API
				authApi.register(this.form).then(res => {
					this.loading = false;
					uni.showToast({ title: '注册成功', icon: 'success' });
					setTimeout(() => {
						uni.navigateBack();
					}, 1500);
				}).catch(err => {
					this.loading = false;
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		padding: 40px 30px;
		background-color: #fff;
		min-height: 100vh;
	}
	.header {
		margin-bottom: 40px;
		text-align: center;
	}
	.title {
		font-size: 24px;
		font-weight: bold;
		color: #333;
	}
	.form-box {
		width: 100%;
	}
	.input-item {
		display: flex;
		align-items: center;
		background-color: #f8f8f8;
		border-radius: 44px;
		padding: 12px 20px;
		margin-bottom: 20px;
	}
	.code-item {
		padding-right: 10px;
	}
	.icon {
		font-size: 20px;
		margin-right: 15px;
		color: #999;
	}
	.input {
		flex: 1;
		font-size: 16px;
		color: #333;
	}
	.code-btn {
		background-color: transparent;
		color: #FF6B35;
		font-size: 13px;
		height: 30px;
		line-height: 30px;
		padding: 0 10px;
		border: 1px solid #FF6B35;
		border-radius: 15px;
		margin-left: 10px;
		flex-shrink: 0;
	}
	.code-btn::after {
		border: none;
	}
	.code-btn[disabled] {
		color: #999;
		border-color: #ccc;
	}
	.submit-btn {
		width: 100%;
		height: 48px;
		line-height: 48px;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #fff;
		font-size: 18px;
		border-radius: 24px;
		margin-top: 30px;
		border: none;
	}
	.submit-btn::after {
		border: none;
	}
	.links {
		margin-top: 20px;
		text-align: center;
	}
	.link {
		font-size: 14px;
		color: #666;
	}
</style>

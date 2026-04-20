<template>
	<view class="container">
		<view class="logo-box">
			<image class="logo" src="/static/logo.png" mode="aspectFit"></image>
			<text class="app-name">校园跑腿</text>
		</view>
		
		<view class="form-box">
			<view class="input-item">
				<text class="icon">📱</text>
				<input class="input" type="number" v-model="form.phone" placeholder="手机号" maxlength="11" />
			</view>
			<view class="input-item code-item">
				<text class="icon">📩</text>
				<input class="input" type="number" v-model="form.code" placeholder="验证码" maxlength="6" />
				<button class="code-btn" :disabled="counting" @click="sendCode">
					{{ counting ? count + 's' : '获取验证码' }}
				</button>
			</view>
			
			<button class="submit-btn" @click="handleLogin" :loading="loading">登 录</button>
			
			<view class="links">
				<text class="link" @click="toRegister">注册账号</text>
				<text class="link" @click="handleSkipLogin" style="color: #999;">跳过登录(测试)</text>
				<text class="link">忘记密码?</text>
			</view>
		</view>
		
		<!-- 微信登录 -->
		<view class="wechat-login" @click="handleWechatLogin">
			<text class="wechat-icon">🟢</text>
			<text class="wechat-text">微信一键登录</text>
		</view>
	</view>
</template>

<script>
	import authApi from '@/api/auth.js'
	import request from '@/utils/request.js'
	
	export default {
		data() {
			return {
				loading: false,
				counting: false, // 是否正在倒计时
				count: 60, // 倒计时秒数
				form: {
					phone: '',
					code: ''
				}
			}
		},
		methods: {
			sendCode() {
				if (!/^1[3-9]\d{9}$/.test(this.form.phone)) {
					return uni.showToast({ title: '请输入正确的手机号', icon: 'none' });
				}
				
				// 模拟发送
				this.counting = true;
				uni.showToast({ title: '验证码已发送 (默认 123456)', icon: 'none' });
				
				let timer = setInterval(() => {
					this.count--;
					if (this.count <= 0) {
						clearInterval(timer);
						this.counting = false;
						this.count = 60;
					}
				}, 1000);
			},
			handleLogin() {
				if (!this.form.phone || !this.form.code) {
					return uni.showToast({ title: '请填写手机号和验证码', icon: 'none' });
				}
				
				this.loading = true;
				authApi.login({
					loginType: 'phone',
					phone: this.form.phone,
					code: this.form.code
				}).then(res => {
					this.loading = false;
					// 保存 Token (res.token)
					request.setToken(res.token);
					// 保存用户信息
					uni.setStorageSync('userInfo', res.userInfo);
					
					uni.showToast({ title: '登录成功' });
					setTimeout(() => {
						uni.switchTab({ url: '/pages/index/index' });
					}, 1500);
				}).catch(err => {
					this.loading = false;
				});
			},
			handleWechatLogin() {
				uni.login({
					provider: 'weixin',
					success: (loginRes) => {
						authApi.login({
							loginType: 'wechat',
							code: loginRes.code
						}).then(res => {
							request.setToken(res.token);
							uni.setStorageSync('userInfo', res.userInfo);
							uni.switchTab({ url: '/pages/index/index' });
						});
					}
				});
			},
			toRegister() {
				uni.navigateTo({ url: '/pages/login/register' });
			},
			// 开发测试用：跳过登录
			handleSkipLogin() {
				// 设置模拟 Token 和用户信息
				request.setToken('mock-token-for-dev');
				uni.setStorageSync('userInfo', {
					id: 1,
					nickname: '测试用户',
					phone: '13888888888',
					avatar: '/static/logo.png',
					gender: 1,
					balance: 999.00
				});
				
				uni.showToast({ title: '已进入测试模式', icon: 'none' });
				setTimeout(() => {
					uni.switchTab({ url: '/pages/index/index' });
				}, 500);
			}
		}
	}
</script>

<style scoped>
	.container {
		padding: 40px 30px;
		background-color: #fff;
		min-height: 100vh;
		display: flex;
		flex-direction: column;
	}
	.logo-box {
		display: flex;
		flex-direction: column;
		align-items: center;
		margin-bottom: 60px;
		margin-top: 40px;
	}
	.logo {
		width: 80px;
		height: 80px;
		margin-bottom: 10px;
	}
	.app-name {
		font-size: 20px;
		font-weight: bold;
		color: #333;
	}
	.form-box {
		width: 100%;
	}
	.input-item {
		display: flex;
		align-items: center;
		border-bottom: 1px solid #eee;
		padding: 15px 0;
		margin-bottom: 20px;
	}
	.icon {
		font-size: 20px;
		margin-right: 15px;
		width: 30px;
		text-align: center;
	}
	.input {
		flex: 1;
		font-size: 16px;
	}
	.code-item {
		position: relative;
	}
	.code-btn {
		background-color: transparent;
		color: #FF6B35;
		font-size: 14px;
		height: 30px;
		line-height: 30px;
		padding: 0 10px;
		border: 1px solid #FF6B35;
		border-radius: 15px;
		z-index: 10;
		margin-left: 10px;
	}
	.code-btn::after {
		border: none;
	}
	.code-btn[disabled] {
		color: #999;
		border-color: #ccc;
		background-color: transparent;
	}
	.submit-btn {
		background: linear-gradient(to right, #FF6B35, #FF8C5A);
		color: #fff;
		border-radius: 40px;
		margin-top: 40px;
		font-size: 18px;
		box-shadow: 0 4px 15px rgba(255, 107, 53, 0.3);
	}
	.links {
		display: flex;
		justify-content: space-between;
		margin-top: 20px;
		font-size: 14px;
		color: #666;
	}
	.wechat-login {
		margin-top: auto;
		display: flex;
		flex-direction: column;
		align-items: center;
		padding-bottom: 40px;
	}
	.wechat-icon {
		font-size: 40px;
		margin-bottom: 5px;
	}
	.wechat-text {
		font-size: 12px;
		color: #999;
	}
</style>

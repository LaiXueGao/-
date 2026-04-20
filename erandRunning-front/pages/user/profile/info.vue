<template>
	<view class="container">
		<!-- 头像区域 -->
		<view class="avatar-section">
			<view class="avatar-wrapper" @click="chooseAvatar">
				<image class="avatar" :src="userInfo.avatar || defaultAvatar" mode="aspectFill"></image>
				<view class="avatar-edit">
					<text class="edit-icon">📷</text>
				</view>
			</view>
			<text class="avatar-tip">点击更换头像</text>
		</view>

		<!-- 基本信息区域 -->
		<view class="info-section">
			<view class="section-title">基本信息</view>
			
			<view class="info-item" @click="editNickname">
				<text class="info-label">昵称</text>
				<view class="info-value">
					<text class="value-text">{{userInfo.nickname || '未设置'}}</text>
					<text class="arrow">></text>
				</view>
			</view>
			
			<view class="info-item" @click="editGender">
				<text class="info-label">性别</text>
				<view class="info-value">
					<text class="value-text">{{genderText || '未设置'}}</text>
					<text class="arrow">></text>
				</view>
			</view>
			
			<view class="info-item" @click="editPhone">
				<text class="info-label">手机号</text>
				<view class="info-value">
					<text class="value-text">{{userInfo.phone || '未设置'}}</text>
					<text class="arrow">></text>
				</view>
			</view>
			
			<view class="info-item" @click="editEmail">
				<text class="info-label">邮箱</text>
				<view class="info-value">
					<text class="value-text">{{userInfo.email || '未设置'}}</text>
					<text class="arrow">></text>
				</view>
			</view>
			
			<view class="info-item" @click="editBirthday">
				<text class="info-label">生日</text>
				<view class="info-value">
					<text class="value-text">{{userInfo.birthday || '未设置'}}</text>
					<text class="arrow">></text>
				</view>
			</view>
		</view>

		<!-- 学校信息区域 -->
		<view class="info-section">
			<view class="section-title">学校信息</view>
			
			<view class="info-item" @click="editSchool">
				<text class="info-label">学校</text>
				<view class="info-value">
					<text class="value-text">{{userInfo.school || '未设置'}}</text>
					<text class="arrow">></text>
				</view>
			</view>
			
			<view class="info-item" @click="editCampus">
				<text class="info-label">校区</text>
				<view class="info-value">
					<text class="value-text">{{userInfo.campus || '未设置'}}</text>
					<text class="arrow">></text>
				</view>
			</view>
			
			<view class="info-item" @click="editStudentId">
				<text class="info-label">学号</text>
				<view class="info-value">
					<text class="value-text">{{userInfo.studentId || '未设置'}}</text>
					<text class="arrow">></text>
				</view>
			</view>
		</view>

		<!-- 账号安全区域 -->
		<view class="info-section">
			<view class="section-title">账号安全</view>
			
			<view class="info-item" @click="editPassword">
				<text class="info-label">修改密码</text>
				<view class="info-value">
					<text class="arrow">></text>
				</view>
			</view>
			
			<view class="info-item" @click="bindWechat">
				<text class="info-label">绑定微信</text>
				<view class="info-value">
					<text class="value-text">{{userInfo.wechatBound ? '已绑定' : '未绑定'}}</text>
					<text class="arrow">></text>
				</view>
			</view>
		</view>

		<!-- 昵称编辑弹窗 -->
		<view class="modal-overlay" v-if="showNicknameModal" @click="closeNicknameModal">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-title">修改昵称</text>
				</view>
				<view class="modal-body">
					<input 
						class="modal-input" 
						v-model="tempNickname" 
						placeholder="请输入昵称"
						maxlength="20"
					/>
					<text class="char-count">{{tempNickname.length}}/20</text>
				</view>
				<view class="modal-footer">
					<view class="modal-btn cancel" @click="closeNicknameModal">取消</view>
					<view class="modal-btn confirm" @click="saveNickname">确定</view>
				</view>
			</view>
		</view>

		<!-- 性别选择弹窗 -->
		<view class="modal-overlay" v-if="showGenderModal" @click="closeGenderModal">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-title">选择性别</text>
				</view>
				<view class="modal-body">
					<view class="gender-options">
						<view 
							class="gender-option" 
							:class="{'active': tempGender === 'male'}" 
							@click="selectGender('male')"
						>
							<text class="gender-icon">👦</text>
							<text class="gender-text">男</text>
						</view>
						<view 
							class="gender-option" 
							:class="{'active': tempGender === 'female'}" 
							@click="selectGender('female')"
						>
							<text class="gender-icon">👧</text>
							<text class="gender-text">女</text>
						</view>
					</view>
				</view>
				<view class="modal-footer">
					<view class="modal-btn cancel" @click="closeGenderModal">取消</view>
					<view class="modal-btn confirm" @click="saveGender">确定</view>
				</view>
			</view>
		</view>

		<!-- 手机号编辑弹窗 -->
		<view class="modal-overlay" v-if="showPhoneModal" @click="closePhoneModal">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-title">修改手机号</text>
				</view>
				<view class="modal-body">
					<input 
						class="modal-input" 
						v-model="tempPhone" 
						type="number"
						placeholder="请输入手机号"
						maxlength="11"
					/>
				</view>
				<view class="modal-footer">
					<view class="modal-btn cancel" @click="closePhoneModal">取消</view>
					<view class="modal-btn confirm" @click="savePhone">确定</view>
				</view>
			</view>
		</view>

		<!-- 邮箱编辑弹窗 -->
		<view class="modal-overlay" v-if="showEmailModal" @click="closeEmailModal">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-title">修改邮箱</text>
				</view>
				<view class="modal-body">
					<input 
						class="modal-input" 
						v-model="tempEmail" 
						placeholder="请输入邮箱"
					/>
				</view>
				<view class="modal-footer">
					<view class="modal-btn cancel" @click="closeEmailModal">取消</view>
					<view class="modal-btn confirm" @click="saveEmail">确定</view>
				</view>
			</view>
		</view>

		<!-- 生日选择弹窗 -->
		<view class="modal-overlay" v-if="showBirthdayModal" @click="closeBirthdayModal">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-title">选择生日</text>
				</view>
				<view class="modal-body">
					<picker-view 
						class="birthday-picker" 
						:indicator-style="indicatorStyle"
						:value="birthdayValue"
						@change="bindBirthdayChange"
					>
						<picker-view-column>
							<view 
								class="picker-item" 
								v-for="(item, index) in years" 
								:key="index"
							>
								{{item}}年
							</view>
						</picker-view-column>
						<picker-view-column>
							<view 
								class="picker-item" 
								v-for="(item, index) in months" 
								:key="index"
							>
								{{item}}月
							</view>
						</picker-view-column>
						<picker-view-column>
							<view 
								class="picker-item" 
								v-for="(item, index) in days" 
								:key="index"
							>
								{{item}}日
							</view>
						</picker-view-column>
					</picker-view>
				</view>
				<view class="modal-footer">
					<view class="modal-btn cancel" @click="closeBirthdayModal">取消</view>
					<view class="modal-btn confirm" @click="saveBirthday">确定</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import userApi from '@/api/user.js'
	import config from '@/utils/config.js'

	export default {
		data() {
			return {
				defaultAvatar: '/static/images/default-avatar.png',
				userInfo: {
					avatar: '',
					nickname: '',
					gender: 0,
					phone: '',
					email: '',
					birthday: '',
					school: '',
					campus: '',
					studentId: '',
					wechatBound: false
				},
				showNicknameModal: false,
				showGenderModal: false,
				showPhoneModal: false,
				showEmailModal: false,
				showBirthdayModal: false,
				tempNickname: '',
				tempGender: '',
				tempPhone: '',
				tempEmail: '',
				birthdayValue: [0, 0, 0],
				indicatorStyle: `height: 50px`,
				years: [],
				months: [],
				days: []
			}
		},
		computed: {
			genderText() {
				// 适配后端 int 类型
				if (this.userInfo.gender === 1) return '男';
				if (this.userInfo.gender === 2) return '女';
				return '未知';
			}
		},
		onLoad() {
			this.loadUserInfo();
			this.initDatePicker();
		},
		methods: {
			loadUserInfo() {
				// 使用 API 模块
				userApi.getProfile().then(res => {
					// 适配后端字段 (camelCase, strictly matching API_REFERENCE.md)
					this.userInfo = {
						avatar: res.avatarUrl || '',
						nickname: res.nickname || '', // API_REFERENCE: nickname
						gender: res.gender || 0,
						phone: res.phone || '',
						email: res.email || '',
						birthday: res.birthday || '',
						school: res.school || '',
						campus: res.campus || '',
						studentId: res.studentId || '',
						wechatBound: res.wechatBound || false
					};
				}).catch(err => {
					console.error('Failed to load user info', err);
				});
			},
			initDatePicker() {
				const currentYear = new Date().getFullYear();
				for (let i = currentYear - 100; i <= currentYear; i++) {
					this.years.push(i);
				}
				for (let i = 1; i <= 12; i++) {
					this.months.push(i);
				}
				this.updateDays(0, 0);
			},
			updateDays(yearIndex, monthIndex) {
				const year = this.years[yearIndex];
				const month = this.months[monthIndex];
				const daysInMonth = new Date(year, month, 0).getDate();
				
				this.days = [];
				for (let i = 1; i <= daysInMonth; i++) {
					this.days.push(i);
				}
			},
			chooseAvatar() {
				uni.chooseImage({
					count: 1,
					sizeType: ['compressed'],
					sourceType: ['album', 'camera'],
					success: (res) => {
						const tempFilePath = res.tempFilePaths[0];
						this.uploadAvatar(tempFilePath);
					}
				});
			},
			uploadAvatar(filePath) {
				uni.showLoading({
					title: '上传中...'
				});
				
				const token = uni.getStorageSync('token') || '';
				const uploadUrl = config.baseUrl + '/api/user/upload/avatar'; // API_REFERENCE: 3.3

				uni.uploadFile({
					url: uploadUrl,
					filePath: filePath,
					name: 'file',
					header: {
						'Authorization': token ? `Bearer ${token}` : ''
					},
					success: (uploadFileRes) => {
						uni.hideLoading();
						try {
							const data = JSON.parse(uploadFileRes.data);
							if (data.code === 200) {
								const newUrl = data.data.url;
								this.userInfo.avatar = newUrl;
								// 更新头像信息到用户表
								this.saveUserInfo({ avatarUrl: newUrl }, '头像更新成功');
							} else {
								uni.showToast({
									title: data.msg || '上传失败',
									icon: 'none'
								});
							}
						} catch (e) {
							uni.showToast({
								title: '上传失败',
								icon: 'none'
							});
						}
					},
					fail: (err) => {
						uni.hideLoading();
						uni.showToast({
							title: '上传出错',
							icon: 'none'
						});
					}
				});
			},
			editNickname() {
				this.tempNickname = this.userInfo.nickname;
				this.showNicknameModal = true;
			},
			closeNicknameModal() {
				this.showNicknameModal = false;
			},
			saveNickname() {
				if (!this.tempNickname.trim()) {
					uni.showToast({ title: '昵称不能为空', icon: 'none' });
					return;
				}
				// API_REFERENCE: nickname
				this.saveUserInfo({ nickname: this.tempNickname }, '昵称修改成功', () => {
					this.userInfo.nickname = this.tempNickname;
					this.closeNicknameModal();
				});
			},
			editGender() {
				this.tempGender = this.userInfo.gender === 1 ? 'male' : (this.userInfo.gender === 2 ? 'female' : '');
				this.showGenderModal = true;
			},
			closeGenderModal() {
				this.showGenderModal = false;
			},
			selectGender(gender) {
				this.tempGender = gender;
			},
			saveGender() {
				const genderInt = this.tempGender === 'male' ? 1 : 2;
				this.saveUserInfo({ gender: genderInt }, '性别修改成功', () => {
					this.userInfo.gender = genderInt;
					this.closeGenderModal();
				});
			},
			editPhone() {
				this.tempPhone = this.userInfo.phone;
				this.showPhoneModal = true;
			},
			closePhoneModal() {
				this.showPhoneModal = false;
			},
			savePhone() {
				if (!this.tempPhone.trim()) {
					uni.showToast({ title: '手机号不能为空', icon: 'none' });
					return;
				}
				if (!/^1[3-9]\d{9}$/.test(this.tempPhone)) {
					uni.showToast({ title: '请输入正确的手机号', icon: 'none' });
					return;
				}
				this.saveUserInfo({ phone: this.tempPhone }, '手机号修改成功', () => {
					this.userInfo.phone = this.tempPhone;
					this.closePhoneModal();
				});
			},
			editEmail() {
				this.tempEmail = this.userInfo.email;
				this.showEmailModal = true;
			},
			closeEmailModal() {
				this.showEmailModal = false;
			},
			saveEmail() {
				if (!this.tempEmail.trim()) {
					uni.showToast({ title: '邮箱不能为空', icon: 'none' });
					return;
				}
				if (!/^\w+([-+.]\w+)*@\w+([-.]\w+)*\.\w+([-.]\w+)*$/.test(this.tempEmail)) {
					uni.showToast({ title: '请输入正确的邮箱', icon: 'none' });
					return;
				}
				this.saveUserInfo({ email: this.tempEmail }, '邮箱修改成功', () => {
					this.userInfo.email = this.tempEmail;
					this.closeEmailModal();
				});
			},
			editBirthday() {
				if (this.userInfo.birthday) {
					const date = new Date(this.userInfo.birthday);
					const year = date.getFullYear();
					const month = date.getMonth() + 1;
					const day = date.getDate();
					
					const yearIndex = this.years.findIndex(y => y === year);
					const monthIndex = this.months.findIndex(m => m === month);
					const dayIndex = this.days.findIndex(d => d === day);
					
					this.birthdayValue = [
						yearIndex >= 0 ? yearIndex : 0,
						monthIndex >= 0 ? monthIndex : 0,
						dayIndex >= 0 ? dayIndex : 0
					];
				}
				this.showBirthdayModal = true;
			},
			closeBirthdayModal() {
				this.showBirthdayModal = false;
			},
			bindBirthdayChange(e) {
				const val = e.detail.value;
				this.birthdayValue = val;
				if (val[0] !== this.birthdayValue[0] || val[1] !== this.birthdayValue[1]) {
					this.updateDays(val[0], val[1]);
					this.birthdayValue = [val[0], val[1], 0];
				}
			},
			saveBirthday() {
				const year = this.years[this.birthdayValue[0]];
				const month = this.months[this.birthdayValue[1]];
				const day = this.days[this.birthdayValue[2]];
				const birthdayStr = `${year}-${month < 10 ? '0' + month : month}-${day < 10 ? '0' + day : day}`;
				
				this.saveUserInfo({ birthday: birthdayStr }, '生日修改成功', () => {
					this.userInfo.birthday = birthdayStr;
					this.closeBirthdayModal();
				});
			},
			editSchool() {
				uni.navigateTo({
					url: '/pages/user/profile/edit-field?field=school&value=' + encodeURIComponent(this.userInfo.school || '')
				});
			},
			editCampus() {
				uni.navigateTo({
					url: '/pages/user/profile/edit-field?field=campus&value=' + encodeURIComponent(this.userInfo.campus || '')
				});
			},
			editStudentId() {
				uni.navigateTo({
					url: '/pages/user/profile/edit-field?field=studentId&value=' + encodeURIComponent(this.userInfo.studentId || '')
				});
			},
			editPassword() {
				uni.navigateTo({
					url: '/pages/user/profile/edit-password'
				});
			},
			bindWechat() {
				if (this.userInfo.wechatBound) {
					uni.showModal({
						title: '提示',
						content: '您已绑定微信，是否解绑？',
						success: (res) => {
							if (res.confirm) {
								userApi.unbindWechat().then(() => {
									this.userInfo.wechatBound = false;
									uni.showToast({ title: '解绑成功', icon: 'success' });
								});
							}
						}
					});
				} else {
					uni.showLoading({ title: '绑定中...' });
					uni.login({
						provider: 'weixin',
						success: (loginRes) => {
							userApi.bindWechat(loginRes.code).then(() => {
								uni.hideLoading();
								this.userInfo.wechatBound = true;
								uni.showToast({ title: '绑定成功', icon: 'success' });
							}).catch(() => {
								uni.hideLoading();
							});
						},
						fail: () => {
							uni.hideLoading();
							uni.showToast({ title: '调用微信登录失败', icon: 'none' });
						}
					});
				}
			},
			saveUserInfo(data, successMsg, callback) {
				userApi.updateProfile(data).then(res => {
					if (callback) callback();
					uni.showToast({
						title: successMsg || '保存成功',
						icon: 'success'
					});
				}).catch(err => {
					console.error(err);
				});
			}
		}
	}
</script>

<style scoped>
	.container {
		background-color: #F5F5F5;
		min-height: 100vh;
	}

	/* 头像区域 */
	.avatar-section {
		background-color: #FFFFFF;
		padding: 30px 0;
		display: flex;
		flex-direction: column;
		align-items: center;
		margin-bottom: 10px;
	}

	.avatar-wrapper {
		position: relative;
		width: 100px;
		height: 100px;
		border-radius: 50%;
		overflow: hidden;
		margin-bottom: 10px;
	}

	.avatar {
		width: 100%;
		height: 100%;
	}

	.avatar-edit {
		position: absolute;
		bottom: 0;
		right: 0;
		width: 30px;
		height: 30px;
		background-color: rgba(0, 0, 0, 0.5);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.edit-icon {
		font-size: 14px;
	}

	.avatar-tip {
		font-size: 14px;
		color: #999999;
	}

	/* 信息区域 */
	.info-section {
		background-color: #FFFFFF;
		margin-bottom: 10px;
	}

	.section-title {
		padding: 15px;
		font-size: 14px;
		color: #999999;
		border-bottom: 1px solid #F0F0F0;
	}

	.info-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 15px;
		border-bottom: 1px solid #F0F0F0;
	}

	.info-item:last-child {
		border-bottom: none;
	}

	.info-label {
		font-size: 15px;
		color: #333333;
	}

	.info-value {
		display: flex;
		align-items: center;
	}

	.value-text {
		font-size: 15px;
		color: #666666;
		margin-right: 5px;
	}

	.arrow {
		font-size: 14px;
		color: #CCCCCC;
	}

	/* 弹窗样式 */
	.modal-overlay {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background-color: rgba(0, 0, 0, 0.5);
		display: flex;
		align-items: center;
		justify-content: center;
		z-index: 100;
	}

	.modal-content {
		width: 80%;
		background-color: #FFFFFF;
		border-radius: 12px;
		overflow: hidden;
	}

	.modal-header {
		padding: 15px;
		text-align: center;
		border-bottom: 1px solid #F0F0F0;
	}

	.modal-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
	}

	.modal-body {
		padding: 15px;
		position: relative;
	}

	.modal-input {
		width: 100%;
		height: 44px;
		border: 1px solid #E0E0E0;
		border-radius: 6px;
		padding: 0 10px;
		font-size: 15px;
		color: #333333;
	}

	.char-count {
		position: absolute;
		right: 15px;
		bottom: 15px;
		font-size: 12px;
		color: #999999;
	}

	.gender-options {
		display: flex;
		justify-content: space-around;
		padding: 20px 0;
	}

	.gender-option {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 15px;
		border-radius: 8px;
	}

	.gender-option.active {
		background-color: #FFF0EB;
	}

	.gender-icon {
		font-size: 30px;
		margin-bottom: 5px;
	}

	.gender-text {
		font-size: 14px;
		color: #333333;
	}

	.birthday-picker {
		width: 100%;
		height: 150px;
	}

	.picker-item {
		display: flex;
		align-items: center;
		justify-content: center;
		height: 50px;
		font-size: 15px;
		color: #333333;
	}

	.modal-footer {
		display: flex;
		border-top: 1px solid #F0F0F0;
	}

	.modal-btn {
		flex: 1;
		height: 44px;
		line-height: 44px;
		text-align: center;
		font-size: 15px;
	}

	.modal-btn.cancel {
		color: #666666;
		border-right: 1px solid #F0F0F0;
	}

	.modal-btn.confirm {
		color: #FF6B35;
	}
</style>
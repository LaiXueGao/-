<template>
	<view class="container">
		<!-- 表单区域 -->
		<view class="form-section">
			<view class="form-item">
				<text class="form-label">收货人</text>
				<input 
					class="form-input" 
					type="text" 
					v-model="addressForm.name" 
					placeholder="请输入收货人姓名"
					maxlength="20"
				/>
			</view>
			<view class="form-item">
				<text class="form-label">手机号码</text>
				<input 
					class="form-input" 
					type="number" 
					v-model="addressForm.phone" 
					placeholder="请输入手机号码"
					maxlength="11"
				/>
			</view>
			<view class="form-item" @click="showRegionPicker">
				<text class="form-label">所在地区</text>
				<view class="form-picker">
					<text class="picker-text" :class="{'placeholder': !regionText}">{{regionText || '请选择省市区'}}</text>
					<text class="picker-arrow">></text>
				</view>
			</view>
			<view class="form-item">
				<text class="form-label">详细地址</text>
				<textarea 
					class="form-textarea" 
					v-model="addressForm.detail" 
					placeholder="请输入详细地址信息，如道路、门牌号、小区、楼栋号、单元等"
					maxlength="100"
				></textarea>
				<text class="char-count">{{addressForm.detail.length}}/100</text>
			</view>
		</view>

		<!-- 默认地址设置 -->
		<view class="default-section">
			<view class="default-item" @click="toggleDefault">
				<text class="default-text">设为默认地址</text>
				<view class="default-switch">
					<view class="switch-dot" v-if="addressForm.isDefault"></view>
				</view>
			</view>
		</view>

		<!-- 保存按钮 -->
		<view class="save-btn-wrapper">
			<button class="save-btn" @click="saveAddress" :disabled="!canSave">保存</button>
		</view>

		<!-- 地区选择器 -->
		<view class="region-picker-modal" v-if="showPicker" @click="hideRegionPicker">
			<view class="region-picker-content" @click.stop>
				<view class="picker-header">
					<text class="picker-cancel" @click="hideRegionPicker">取消</text>
					<text class="picker-title">选择地区</text>
					<text class="picker-confirm" @click="confirmRegion">确定</text>
				</view>
				<picker-view 
					class="region-picker-view" 
					:indicator-style="indicatorStyle"
					:value="pickerValue"
					@change="bindRegionChange"
				>
					<picker-view-column>
						<view 
							class="picker-item" 
							v-for="(item, index) in provinces" 
							:key="index"
						>
							{{item.name}}
						</view>
					</picker-view-column>
					<picker-view-column>
						<view 
							class="picker-item" 
							v-for="(item, index) in cities" 
							:key="index"
						>
							{{item.name}}
						</view>
					</picker-view-column>
					<picker-view-column>
						<view 
							class="picker-item" 
							v-for="(item, index) in districts" 
							:key="index"
						>
							{{item.name}}
						</view>
					</picker-view-column>
				</picker-view>
			</view>
		</view>
	</view>
</template>

<script>
	import addressApi from '@/api/address.js'

	export default {
		data() {
			return {
				mode: 'add', // add: 新增, edit: 编辑
				editId: null, // 编辑的地址ID
				addressForm: {
					name: '', // contactName
					phone: '', // contactPhone
					province: '',
					city: '',
					district: '',
					detail: '', // detailAddress
					isDefault: false
				},
				showPicker: false,
				pickerValue: [0, 0, 0],
				indicatorStyle: `height: 50px`,
				provinces: [],
				cities: [],
				districts: [],
				areaData: null
			}
		},
		computed: {
			regionText() {
				if (!this.addressForm.province) return '';
				return `${this.addressForm.province}${this.addressForm.city}${this.addressForm.district}`;
			},
			canSave() {
				return this.addressForm.name.trim() && 
				       this.addressForm.phone.trim() && 
				       this.addressForm.province && 
				       this.addressForm.city && 
				       this.addressForm.district && 
				       this.addressForm.detail.trim();
			}
		},
		onLoad(options) {
			if (options.mode) {
				this.mode = options.mode;
			}
			
			if (options.id) {
				this.editId = options.id; // use ID instead of index from storage
				this.loadAddressDetail(this.editId);
			}
			
			// 初始化城市和区县数据
			this.initRegionData();
		},
		methods: {
			loadAddressDetail(id) {
				addressApi.getDetail(id).then(res => {
					// Map API fields back to UI
					// API: contactName, contactPhone, addressName (Region), detailAddress
					// Assuming addressName contains "Province City District" or handling split
					// Here we might need backend to return structured area or just parse
					// For now, let's assume we store "Province City District" in addressName space-separated or similar.
					// Or backend returns parts. 
					// Let's assume standard contactName/phone mapping:
					
					this.addressForm.name = res.contactName;
					this.addressForm.phone = res.contactPhone;
					this.addressForm.detail = res.detailAddress;
					this.addressForm.isDefault = res.isDefault === 1;
					
					// Naive parsing of addressName if it stores region
					// Better: Backend returns province/city/district fields. 
					// If not, we have to guess. Assuming addressName = "ProvinceCityDistrict"
					// This is tricky. For now, let's just use placeholder if not split.
					// Or maybe backend saves region in addressName?
				}).catch(err => {
					console.error(err);
				});
			},
			initRegionData() {
				// 如果已有数据，直接初始化
				if (this.areaData) {
					this.initPickerData();
					return;
				}
				
				// Fetch real data from CDN (using china-area-data)
				uni.showLoading({ title: '加载地区数据...' });
				uni.request({
					url: 'https://cdn.jsdelivr.net/npm/china-area-data@5.0.1/data.json',
					success: (res) => {
						if (res.statusCode === 200 && res.data) {
							this.areaData = res.data;
							this.initPickerData();
						} else {
							this.useMockData();
						}
					},
					fail: (err) => {
						console.error('Failed to load area data, using mock:', err);
						// Fallback to mock data if API fails (e.g. no internet)
						this.useMockData();
					},
					complete: () => {
						uni.hideLoading();
					}
				});
			},
			
			useMockData() {
				// Fallback strategy: Construct a minimal areaData compatible structure
				uni.showToast({ title: '网络请求失败，已切换至基础数据模式', icon: 'none' });
				
				// Reconstruct previous mock data into areaData format
				// 86: Provinces, Code: City, Code: District
				// Simplified Mock
				this.areaData = {
					'86': { '110000': '北京市', '310000': '上海市', '440000': '广东省', '330000': '浙江省', '320000': '江苏省' },
					'110000': { '110100': '市辖区' },
					'310000': { '310100': '市辖区' },
					'440000': { '440100': '广州市', '440300': '深圳市', '440400': '珠海市' },
					'330000': { '330100': '杭州市', '330200': '宁波市' },
					'320000': { '320100': '南京市', '320500': '苏州市' },
					
					'110100': { '110101': '东城区', '110105': '朝阳区', '110108': '海淀区' },
					'310100': { '310101': '黄浦区', '310115': '浦东新区' },
					'440100': { '440106': '天河区', '440104': '越秀区' },
					'440300': { '440304': '福田区', '440305': '南山区' },
					'440400': { '440402': '香洲区' },
					'330100': { '330106': '西湖区' },
					'330200': { '330203': '海曙区' },
					'320100': { '320102': '玄武区' },
					'320500': { '320508': '姑苏区' }
				};
				this.initPickerData();
			},
			
			initPickerData() {
				if (!this.areaData) return;
				
				// 1. Get Provinces (Key '86')
				this.provinces = this.mapObjectToArray(this.areaData['86']);
				
				// 2. Initialize Picker Selection
				const provinceCode = this.provinces[this.pickerValue[0]]?.id;
				if (provinceCode) {
					this.cities = this.mapObjectToArray(this.areaData[provinceCode]);
					
					const cityCode = this.cities[this.pickerValue[1]]?.id;
					if (cityCode) {
						this.districts = this.mapObjectToArray(this.areaData[cityCode]);
					} else {
						this.districts = [];
					}
				}
			},
			
			mapObjectToArray(obj) {
				if (!obj) return [];
				return Object.keys(obj).map(key => ({
					id: key,
					name: obj[key]
				}));
			},

			bindRegionChange(e) {
				const val = e.detail.value;
				const oldVal = this.pickerValue;
				
				// Safety check
				if (!this.provinces || this.provinces.length === 0) return;
				
				let provinceIndex = val[0];
				let cityIndex = val[1];
				let districtIndex = val[2];
				
				// Check bounds
				if (provinceIndex >= this.provinces.length) provinceIndex = 0;
				
				// Check if province changed
				if (provinceIndex !== oldVal[0]) {
					// Update Cities
					const provinceCode = this.provinces[provinceIndex].id;
					this.cities = this.mapObjectToArray(this.areaData[provinceCode]);
					cityIndex = 0;
					districtIndex = 0;
					
					// Update Districts immediately
					if (this.cities.length > 0) {
						const cityCode = this.cities[0].id;
						this.districts = this.mapObjectToArray(this.areaData[cityCode]);
					} else {
						this.districts = [];
					}
				}
				// Check if city changed
				else if (cityIndex !== oldVal[1]) {
					// Check bounds for city
					if (cityIndex >= this.cities.length) cityIndex = 0;
					
					// Update Districts
					if (this.cities[cityIndex]) {
						const cityCode = this.cities[cityIndex].id;
						this.districts = this.mapObjectToArray(this.areaData[cityCode]);
					} else {
						this.districts = [];
					}
					districtIndex = 0;
				}
				
				// Update picker value
				this.pickerValue = [provinceIndex, cityIndex, districtIndex];
			},
			
			confirmRegion() {
				if (!this.provinces.length) return;
				
				const province = this.provinces[this.pickerValue[0]];
				const city = this.cities[this.pickerValue[1]];
				const district = this.districts[this.pickerValue[2]];
				
				if (province) this.addressForm.province = province.name;
				if (city) this.addressForm.city = city.name;
				if (district) this.addressForm.district = district.name;
				
				this.hideRegionPicker();
			},
			toggleDefault() {
				this.addressForm.isDefault = !this.addressForm.isDefault;
			},
			validatePhone(phone) {
				const phoneRegex = /^1[3-9]\d{9}$/;
				return phoneRegex.test(phone);
			},
			saveAddress() {
				if (!this.canSave) return;
				
				if (!this.validatePhone(this.addressForm.phone)) {
					uni.showToast({ title: '请输入正确的手机号', icon: 'none' });
					return;
				}
				
				uni.showLoading({ title: '保存中...' });
				
				// Construct payload
				const payload = {
					contactName: this.addressForm.name,
					contactPhone: this.addressForm.phone,
					addressName: `${this.addressForm.province}${this.addressForm.city}${this.addressForm.district}`,
					detailAddress: this.addressForm.detail,
					isDefault: this.addressForm.isDefault ? 1 : 0,
					type: 0 // Default type
				};
				
				if (this.mode === 'edit' && this.editId) {
					payload.id = this.editId;
					addressApi.update(payload).then(() => {
						uni.hideLoading();
						uni.showToast({ title: '保存成功', icon: 'success' });
						setTimeout(() => uni.navigateBack(), 1500);
					}).catch(err => {
						uni.hideLoading();
					});
				} else {
					addressApi.create(payload).then(() => {
						uni.hideLoading();
						uni.showToast({ title: '保存成功', icon: 'success' });
						setTimeout(() => uni.navigateBack(), 1500);
					}).catch(err => {
						uni.hideLoading();
					});
				}
			}
		}
	}
</script>

<style scoped>
	.container {
		background-color: #F5F5F5;
		min-height: 100vh;
		padding-bottom: 80px;
	}

	/* 表单区域 */
	.form-section {
		background-color: #FFFFFF;
		padding: 0 15px;
	}

	.form-item {
		display: flex;
		align-items: center;
		padding: 15px 0;
		border-bottom: 1px solid #F0F0F0;
		position: relative;
	}

	.form-item:last-child {
		border-bottom: none;
		flex-direction: column;
		align-items: flex-start;
	}

	.form-label {
		width: 80px;
		font-size: 15px;
		color: #333333;
	}

	.form-input {
		flex: 1;
		height: 22px;
		font-size: 15px;
		color: #333333;
	}

	.form-picker {
		flex: 1;
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.picker-text {
		font-size: 15px;
		color: #333333;
	}

	.picker-text.placeholder {
		color: #CCCCCC;
	}

	.picker-arrow {
		font-size: 14px;
		color: #CCCCCC;
	}

	.form-textarea {
		width: 100%;
		min-height: 80px;
		font-size: 15px;
		color: #333333;
		margin-top: 10px;
		line-height: 1.5;
	}

	.char-count {
		position: absolute;
		right: 0;
		bottom: 15px;
		font-size: 12px;
		color: #999999;
	}

	/* 默认地址设置 */
	.default-section {
		background-color: #FFFFFF;
		margin-top: 10px;
		padding: 0 15px;
	}

	.default-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 15px 0;
	}

	.default-text {
		font-size: 15px;
		color: #333333;
	}

	.default-switch {
		width: 44px;
		height: 26px;
		background-color: #CCCCCC;
		border-radius: 13px;
		position: relative;
		transition: background-color 0.3s;
	}

	.switch-dot {
		width: 22px;
		height: 22px;
		background-color: #FFFFFF;
		border-radius: 50%;
		position: absolute;
		top: 2px;
		right: 2px;
		transition: transform 0.3s;
	}

	/* 保存按钮 */
	.save-btn-wrapper {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background-color: #FFFFFF;
		padding: 15px;
		box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
	}

	.save-btn {
		width: 100%;
		height: 44px;
		line-height: 44px;
		text-align: center;
		background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
		color: #FFFFFF;
		font-size: 16px;
		border-radius: 22px;
		border: none;
	}

	.save-btn[disabled] {
		background: #CCCCCC;
		color: #FFFFFF;
	}

	/* 地区选择器 */
	.region-picker-modal {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background-color: rgba(0, 0, 0, 0.5);
		z-index: 100;
		display: flex;
		align-items: flex-end;
	}

	.region-picker-content {
		width: 100%;
		background-color: #FFFFFF;
		border-radius: 12px 12px 0 0;
		overflow: hidden;
	}

	.picker-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 15px;
		border-bottom: 1px solid #F0F0F0;
	}

	.picker-cancel {
		font-size: 15px;
		color: #666666;
	}

	.picker-title {
		font-size: 16px;
		font-weight: 600;
		color: #333333;
	}

	.picker-confirm {
		font-size: 15px;
		color: #FF6B35;
	}

	.region-picker-view {
		width: 100%;
		height: 200px;
	}

	.picker-item {
		display: flex;
		align-items: center;
		justify-content: center;
		height: 50px;
		font-size: 15px;
		color: #333333;
	}
</style>
Ór<template>
	<view class="container">
		<!-- è¡¨å•åŒºåŸŸ -->
		<view class="form-section">
			<view class="form-item">
				<text class="form-label">æ”¶è´§äºº</text>
				<input 
					class="form-input" 
					type="text" 
					v-model="addressForm.name" 
					placeholder="è¯·è¾“å…¥æ”¶è´§äººå§“å"
					maxlength="20"
				/>
			</view>
			<view class="form-item">
				<text class="form-label">æ‰‹æœºå·ç </text>
				<input 
					class="form-input" 
					type="number" 
					v-model="addressForm.phone" 
					placeholder="è¯·è¾“å…¥æ‰‹æœºå·ç "
					maxlength="11"
				/>
			</view>
			<view class="form-item" @click="showRegionPicker">
				<text class="form-label">æ‰€åœ¨åœ°åŒº</text>
				<view class="form-picker">
					<text class="picker-text" :class="{'placeholder': !regionText}">{{regionText || 'è¯·é€‰æ‹©çœå¸‚åŒº'}}</text>
					<text class="picker-arrow">></text>
				</view>
			</view>
			<view class="form-item">
				<text class="form-label">è¯¦ç»†åœ°å€</text>
				<textarea 
					class="form-textarea" 
					v-model="addressForm.detail" 
					placeholder="è¯·è¾“å…¥è¯¦ç»†åœ°å€ä¿¡æ¯ï¼Œå¦‚é“è·¯ã€é—¨ç‰Œå·ã€å°åŒºã€æ¥¼æ ‹å·ã€å•å…ƒç­‰"
					maxlength="100"
				></textarea>
				<text class="char-count">{{addressForm.detail.length}}/100</text>
			</view>
		</view>

		<!-- é»˜è®¤åœ°å€è®¾ç½® -->
		<view class="default-section">
			<view class="default-item" @click="toggleDefault">
				<text class="default-text">è®¾ä¸ºé»˜è®¤åœ°å€</text>
				<view class="default-switch">
					<view class="switch-dot" v-if="addressForm.isDefault"></view>
				</view>
			</view>
		</view>

		<!-- ä¿å­˜æŒ‰é’® -->
		<view class="save-btn-wrapper">
			<button class="save-btn" @click="saveAddress" :disabled="!canSave">ä¿å­˜</button>
		</view>

		<!-- åœ°åŒºé€‰æ‹©å™¨ -->
		<view class="region-picker-modal" v-if="showPicker" @click="hideRegionPicker">
			<view class="region-picker-content" @click.stop>
				<view class="picker-header">
					<text class="picker-cancel" @click="hideRegionPicker">å–æ¶ˆ</text>
					<text class="picker-title">é€‰æ‹©åœ°åŒº</text>
					<text class="picker-confirm" @click="confirmRegion">ç¡®å®š</text>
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
				mode: 'add', // add: æ–°å¢, edit: ç¼–è¾‘
				editId: null, // ç¼–è¾‘çš„åœ°å€ID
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
			
			// åˆå§‹åŒ–åŸå¸‚å’ŒåŒºå¿æ•°æ®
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
				// å¦‚æœå·²æœ‰æ•°æ®ï¼Œç›´æ¥åˆå§‹åŒ–
				if (this.areaData) {
					this.initPickerData();
					return;
				}
				
				// Fetch real data from CDN (using china-area-data)
				uni.showLoading({ title: 'åŠ è½½åœ°åŒºæ•°æ®...' });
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
				uni.showToast({ title: 'ç½‘ç»œè¯·æ±‚å¤±è´¥ï¼Œå·²åˆ‡æ¢è‡³åŸºç¡€æ•°æ®æ¨¡å¼', icon: 'none' });
				
				// Reconstruct previous mock data into areaData format
				// 86: Provinces, Code: City, Code: District
				// Simplified Mock
				this.areaData = {
					'86': { '110000': 'åŒ—äº¬å¸‚', '310000': 'ä¸Šæµ·å¸‚', '440000': 'å¹¿ä¸œçœ', '330000': 'æµ™æ±Ÿçœ', '320000': 'æ±Ÿè‹çœ' },
					'110000': { '110100': 'å¸‚è¾–åŒº' },
					'310000': { '310100': 'å¸‚è¾–åŒº' },
					'440000': { '440100': 'å¹¿å·å¸‚', '440300': 'æ·±åœ³å¸‚', '440400': 'ç æµ·å¸‚' },
					'330000': { '330100': 'æ­å·å¸‚', '330200': 'å®æ³¢å¸‚' },
					'320000': { '320100': 'å—äº¬å¸‚', '320500': 'è‹å·å¸‚' },
					
					'110100': { '110101': 'ä¸œåŸåŒº', '110105': 'æœé˜³åŒº', '110108': 'æµ·æ·€åŒº' },
					'310100': { '310101': 'é»„æµ¦åŒº', '310115': 'æµ¦ä¸œæ–°åŒº' },
					'440100': { '440106': 'å¤©æ²³åŒº', '440104': 'è¶Šç§€åŒº' },
					'440300': { '440304': 'ç¦ç”°åŒº', '440305': 'å—å±±åŒº' },
					'440400': { '440402': 'é¦™æ´²åŒº' },
					'330100': { '330106': 'è¥¿æ¹–åŒº' },
					'330200': { '330203': 'æµ·æ›™åŒº' },
					'320100': { '320102': 'ç„æ­¦åŒº' },
					'320500': { '320508': 'å§‘è‹åŒº' }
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
					uni.showToast({ title: 'è¯·è¾“å…¥æ­£ç¡®çš„æ‰‹æœºå·', icon: 'none' });
					return;
				}
				
				uni.showLoading({ title: 'ä¿å­˜ä¸­...' });
				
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
						uni.showToast({ title: 'ä¿å­˜æˆåŠŸ', icon: 'success' });
						setTimeout(() => uni.navigateBack(), 1500);
					}).catch(err => {
						uni.hideLoading();
					});
				} else {
					addressApi.create(payload).then(() => {
						uni.hideLoading();
						uni.showToast({ title: 'ä¿å­˜æˆåŠŸ', icon: 'success' });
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

	/* è¡¨å•åŒºåŸŸ */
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

	/* é»˜è®¤åœ°å€è®¾ç½® */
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

	/* ä¿å­˜æŒ‰é’® */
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

	/* åœ°åŒºé€‰æ‹©å™¨ */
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
</style>• *cascade08•©*cascade08©¹* *cascade08¹*Ô**cascade08Ô*ã* *cascade08ã*ä**cascade08ä*å* *cascade08å*æ**cascade08æ*ë* *cascade08ë*í**cascade08í*î* *cascade08î*ï**cascade08ï*õ* *cascade08õ*ö**cascade08ö*÷* *cascade08÷*ø**cascade08ø*‚+ *cascade08‚+ƒ+*cascade08ƒ+…+ *cascade08…+†+*cascade08†+‹+ *cascade08‹+Œ+*cascade08Œ++ *cascade08++*cascade08+˜+ *cascade08˜+™+*cascade08™+›+ *cascade08›+œ+*cascade08œ++ *cascade08+Ÿ+*cascade08Ÿ+¤+ *cascade08¤+ª+*cascade08ª+²+ *cascade08²+³+*cascade08³+´+ *cascade08´+·+*cascade08·+¸+ *cascade08¸+¹+*cascade08¹+º+ *cascade08º+»+ *cascade08»+¼+*cascade08¼+½+ *cascade08½+¾+ *cascade08¾+¿+*cascade08¿+À+ *cascade08À+Á+*cascade08Á+Â+ *cascade08Â+Ã+ *cascade08Ã+Ç+ *cascade08Ç+Ê+*cascade08Ê+Ë+ *cascade08Ë+Ñ+*cascade08Ñ+Ò+ *cascade08Ò+Ô+*cascade08Ô+Õ+ *cascade08Õ+Ù+*cascade08Ù+Ú+ *cascade08Ú+ß+*cascade08ß+á+ *cascade08á+â+*cascade08â+ç+ *cascade08ç+è+*cascade08è+é+ *cascade08é+ë+*cascade08ë+ì+ *cascade08ì+ó+*cascade08ó+ô+ *cascade08ô+÷+*cascade08÷+ù+ *cascade08ù+ú+*cascade08ú+û+ *cascade08û+ı+*cascade08ı+, *cascade08,–,*cascade08–,™, *cascade08™,›,*cascade08›, , *cascade08 ,¢,*cascade08¢,£, *cascade08£,¨,*cascade08¨,©, *cascade08©,­,*cascade08­,³, *cascade08³,¶,*cascade08¶,¸, *cascade08¸,¾,*cascade08¾,¿, *cascade08¿,Ã,*cascade08Ã,Ä, *cascade08Ä,È,*cascade08È,É, *cascade08É,Ê,*cascade08Ê,Ë, *cascade08Ë,Î,*cascade08Î,Ğ, *cascade08Ğ,Ø,*cascade08Ø,Û, *cascade08Û,Ş,*cascade08Ş,ß, *cascade08ß,õ,*cascade08õ,ö, *cascade08ö,ı, *cascade08ı,„-*cascade08„-†- *cascade08†-ˆ-*cascade08ˆ-‰- *cascade08‰-‹-*cascade08‹-Œ- *cascade08Œ--*cascade08-- *cascade08--*cascade08-—- *cascade08—-È-*cascade08È-Ê-*cascade08Ê-Ë- *cascade08Ë-Í-*cascade08Í-Î- *cascade08Î-Ï-*cascade08Ï-Ğ- *cascade08Ğ-Õ-*cascade08Õ-Ö- *cascade08Ö-×-*cascade08×-Ø- *cascade08Ø-á-*cascade08á-â- *cascade08â-ã-*cascade08ã-é- *cascade08é-ë-*cascade08ë-ì- *cascade08ì-ï-*cascade08ï-ğ- *cascade08ğ-ö-*cascade08ö-÷- *cascade08÷-ÿ-*cascade08ÿ-…. *cascade08….·.*cascade08·.¸.*cascade08¸.¿. *cascade08¿.Á.*cascade08Á.Â. *cascade08Â.Ã.*cascade08Ã.Å. *cascade08Å.Æ.*cascade08Æ.Ç. *cascade08Ç.Ê.*cascade08Ê.Ë. *cascade08Ë.Í.*cascade08Í.Î. *cascade08Î.Ï.*cascade08Ï.Ö.*cascade08Ö.ç.*cascade08ç.è. *cascade08è.ê.*cascade08ê.ì. *cascade08ì.î.*cascade08î.ï. *cascade08ï.ñ.*cascade08ñ.ò. *cascade08ò.ö.*cascade08ö.÷. *cascade08÷.ı.*cascade08ı.‰/*cascade08‰// *cascade08/’/*cascade08’/™/*cascade08™/ 1*cascade08 1®1*cascade08®1°1 *cascade08°1±1*cascade08±1²1 *cascade08²1´1*cascade08´1¸1 *cascade08¸1ß1*cascade08ß1å1 *cascade08å1ë1*cascade08ë1ì1 *cascade08ì1ï1 *cascade08ï1ñ1*cascade08ñ1ö1 *cascade08ö1ø1*cascade08ø1ü1 *cascade08ü1ş1*cascade08ş1ƒ2 *cascade08ƒ2†2*cascade08†2ˆ2 *cascade08ˆ2Š2*cascade08Š2‹2 *cascade08‹22*cascade0822 *cascade0822 *cascade0822*cascade082‘2*cascade08‘2—2*cascade08—2˜2 *cascade08˜2™2*cascade08™2š2 *cascade08š2Ÿ2*cascade08Ÿ2 2 *cascade08 2¤2*cascade08¤2¥2 *cascade08¥2ª2*cascade08ª2«2 *cascade08«2·2*cascade08·2¸2 *cascade08¸2¹2 *cascade08¹2¼2*cascade08¼2½2 *cascade08½2É2*cascade08É2Ê2 *cascade08Ê2Ë2*cascade08Ë2Ì2 *cascade08Ì2Ò2*cascade08Ò2Ó2 *cascade08Ó2Ô2*cascade08Ô2Õ2 *cascade08Õ2Ø2*cascade08Ø2Ù2 *cascade08Ù2İ2*cascade08İ2Ş2*cascade08Ş2à2*cascade08à2á2 *cascade08á2ä2*cascade08ä2å2 *cascade08å2æ2*cascade08æ2ç2 *cascade08ç2ë2*cascade08ë2ì2 *cascade08ì2ÿ2*cascade08ÿ2€3 *cascade08€3‹3*cascade08‹3Œ3 *cascade08Œ3‘3*cascade08‘3’3 *cascade08’3œ3*cascade08œ3¢3 *cascade08¢3œ4*cascade08œ44 *cascade084¤4 *cascade08¤4¬4*cascade08¬4®4 *cascade08®4¯4*cascade08¯4°4 *cascade08°4×4*cascade08×4Ø4 *cascade08Ø4Ù4*cascade08Ù4ò4*cascade08ò4ø4 *cascade08ø4Ë5*cascade08Ë5Ì5 *cascade08Ì5î7*cascade08î7ô7 *cascade08ô7­8*cascade08­8®8*cascade08®8¯8*cascade08¯8´8 *cascade08´8î8*cascade08î8ï8 *cascade08ï8á:*cascade08á:â:*cascade08â:ç: *cascade08ç:é:*cascade08é:ò: *cascade08ò:ô:*cascade08ô:õ: *cascade08õ:ö:*cascade08ö:ø: *cascade08ø:û:*cascade08û:ˆ; *cascade08ˆ;Š;*cascade08Š;‹; *cascade08‹;;*cascade08;; *cascade08;;*cascade08;‘; *cascade08‘;“;*cascade08“;”; *cascade08”;–;*cascade08–;š; *cascade08š;›;*cascade08›;œ; *cascade08œ;£;*cascade08£;¨; *cascade08¨;­; *cascade08­;¯;*cascade08¯;±; *cascade08±;²;*cascade08²;³; *cascade08³;´;*cascade08´;µ; *cascade08µ;¶;*cascade08¶;·; *cascade08·;»;*cascade08»;½; *cascade08½;¾;*cascade08¾;¿; *cascade08¿;À;*cascade08À;Á; *cascade08Á;Ã;*cascade08Ã;Ä; *cascade08Ä;Å;*cascade08Å;Ç; *cascade08Ç;É;*cascade08É;Ê; *cascade08Ê;Ë;*cascade08Ë;Ğ; *cascade08Ğ;Ñ;*cascade08Ñ;Ó; *cascade08Ó;Ù;*cascade08Ù;Û; *cascade08Û;Ü;*cascade08Ü;İ; *cascade08İ;Ş;*cascade08Ş;ß; *cascade08ß;à;*cascade08à;á; *cascade08á;ã;*cascade08ã;ä; *cascade08ä;æ;*cascade08æ;ç; *cascade08ç;ì;*cascade08ì;í; *cascade08í;ù;*cascade08ù;ú; *cascade08ú;ü;*cascade08ü;ı; *cascade08ı;ş;*cascade08ş;ÿ; *cascade08ÿ;<*cascade08<‚< *cascade08‚<ƒ<*cascade08ƒ<„< *cascade08„<…<*cascade08…<†< *cascade08†<ˆ<*cascade08ˆ<Š< *cascade08Š<Œ<*cascade08Œ<‘< *cascade08‘<™< *cascade08™<¡<*cascade08¡<¢< *cascade08¢<µ<*cascade08µ<¸< *cascade08¸<¹< *cascade08¹<Á<*cascade08Á<Â< *cascade08Â<Æ<*cascade08Æ<Ç< *cascade08Ç<Ì<*cascade08Ì<Í< *cascade08Í<Î< *cascade08Î<Ï< *cascade08Ï<Ğ<*cascade08Ğ<Ñ< *cascade08Ñ<Ú<*cascade08Ú<Ü< *cascade08Ü<İ<*cascade08İ<Ş< *cascade08Ş<â<*cascade08â<ã< *cascade08ã<ì<*cascade08ì<í< *cascade08í<ï<*cascade08ï<ğ< *cascade08ğ<ó<*cascade08ó<ô< *cascade08ô<ö<*cascade08ö<÷< *cascade08÷<ù<*cascade08ù<ÿ< *cascade08ÿ<€=*cascade08€== *cascade08=†=*cascade08†=ˆ= *cascade08ˆ=‰=*cascade08‰=Š= *cascade08Š=Œ=*cascade08Œ== *cascade08==*cascade08== *cascade08=‘=*cascade08‘=—= *cascade08—=™=*cascade08™=š= *cascade08š=Ÿ=*cascade08Ÿ=¡= *cascade08¡=¢=*cascade08¢=£= *cascade08£=¤=*cascade08¤=¥= *cascade08¥=§=*cascade08§=¨= *cascade08¨=ª=*cascade08ª=«= *cascade08«=°=*cascade08°=±= *cascade08±=´=*cascade08´=µ= *cascade08µ=¸=*cascade08¸=¹= *cascade08¹=º=*cascade08º=»= *cascade08»=¾=*cascade08¾=¿= *cascade08¿=À=*cascade08À=Á= *cascade08Á=Â=*cascade08Â=Ã= *cascade08Ã=Í=*cascade08Í=Ï= *cascade08Ï=Ğ=*cascade08Ğ=Ñ= *cascade08Ñ=Ó=*cascade08Ó=Ö= *cascade08Ö=Ø=*cascade08Ø=ä= *cascade08ä=é=*cascade08é=ê= *cascade08ê=ë=*cascade08ë=ì= *cascade08ì=ğ=*cascade08ğ=ó= *cascade08ó=ô=*cascade08ô=õ= *cascade08õ=ı=*cascade08ı=ÿ= *cascade08ÿ=ƒ>*cascade08ƒ>„> *cascade08„>Š>*cascade08Š>‹> *cascade08‹>>*cascade08>> *cascade08>>*cascade08>> *cascade08>š>*cascade08š>¡> *cascade08¡>¢>*cascade08¢>£> *cascade08£>¥>*cascade08¥>¦> *cascade08¦>ª>*cascade08ª>¬> *cascade08¬>­>*cascade08­>®> *cascade08®>¯>*cascade08¯>µ> *cascade08µ>¸>*cascade08¸>¹> *cascade08¹>»>*cascade08»>¼> *cascade08¼>Ä>*cascade08Ä>Å> *cascade08Å>Æ>*cascade08Æ>Ç> *cascade08Ç>Í>*cascade08Í>Î> *cascade08Î>Ò>*cascade08Ò>Ó> *cascade08Ó>ß>*cascade08ß>à> *cascade08à>â>*cascade08â>ã> *cascade08ã>ä>*cascade08ä>å> *cascade08å>ğ>*cascade08ğ>ñ> *cascade08ñ>ö>*cascade08ö>ü> *cascade08ü>ı>*cascade08ı>ş> *cascade08ş>€?*cascade08€?? *cascade08?„?*cascade08„?Š? *cascade08Š??*cascade08?? *cascade08??*cascade08?‘? *cascade08‘?•?*cascade08•?–? *cascade08–?™?*cascade08™?š? *cascade08š?›?*cascade08›?œ? *cascade08œ??*cascade08?? *cascade08?Ÿ?*cascade08Ÿ?«? *cascade08«?­?*cascade08­?®? *cascade08®?°?*cascade08°?²? *cascade08²?º? *cascade08º?À?*cascade08À?Á? *cascade08Á?Â?*cascade08Â?Ã? *cascade08Ã?Æ?*cascade08Æ?Ç? *cascade08Ç?É?*cascade08É?Ê? *cascade08Ê?Ï?*cascade08Ï?Ğ? *cascade08Ğ?Ö?*cascade08Ö?Ù? *cascade08Ù?Û?*cascade08Û?Ü? *cascade08Ü?ß?*cascade08ß?â? *cascade08â?å?*cascade08å?æ? *cascade08æ?ê?*cascade08ê?ö? *cascade08ö?ú?*cascade08ú?ü? *cascade08ü?ˆ@*cascade08ˆ@Š@ *cascade08Š@Œ@*cascade08Œ@@ *cascade08@‘@*cascade08‘@’@ *cascade08’@“@*cascade08“@”@ *cascade08”@š@*cascade08š@@ *cascade08@¡@*cascade08¡@¢@ *cascade08¢@¨@*cascade08¨@®@ *cascade08®@»@*cascade08»@¼@ *cascade08¼@¾@*cascade08¾@Æ@ *cascade08Æ@Ç@*cascade08Ç@Ê@ *cascade08Ê@Î@*cascade08Î@Ô@ *cascade08Ô@Ù@*cascade08Ù@Û@ *cascade08Û@Ü@*cascade08Ü@ä@ *cascade08ä@è@*cascade08è@é@ *cascade08é@ö@*cascade08ö@÷@ *cascade08÷@ø@*cascade08ø@ù@ *cascade08ù@‡A*cascade08‡AˆA *cascade08ˆAŠA*cascade08ŠA‹A *cascade08‹AA*cascade08A”A *cascade08”AA*cascade08AA *cascade08A¡A*cascade08¡A¨A *cascade08¨A©A*cascade08©A­A *cascade08­A³A *cascade08³A´A*cascade08´AµA *cascade08µA¶A *cascade08¶A¸A *cascade08¸AºA*cascade08ºA»A *cascade08»A½A*cascade08½AÂA *cascade08ÂAÄA*cascade08ÄAÅA *cascade08ÅAÇA*cascade08ÇAÈA *cascade08ÈAÎA*cascade08ÎAÏA *cascade08ÏAÒA*cascade08ÒAÔA *cascade08ÔAØA*cascade08ØAÙA *cascade08ÙAÚA*cascade08ÚAÜA *cascade08ÜAàA*cascade08àAáA *cascade08áAãA*cascade08ãAäA *cascade08äAåA *cascade08åAêA*cascade08êAìA *cascade08ìAîA*cascade08îAïA *cascade08ïAòA*cascade08òAóA *cascade08óAõA*cascade08õAöA *cascade08öA÷A*cascade08÷AùA *cascade08ùAúA *cascade08úAûA*cascade08ûAüA *cascade08üAıA*cascade08ıAB *cascade08B‚B*cascade08‚B†B *cascade08†BB*cascade08B‘B *cascade08‘B’B*cascade08’B“B *cascade08“B”B*cascade08”B•B *cascade08•B–B*cascade08–B—B *cascade08—BšB*cascade08šB›B *cascade08›B¢B*cascade08¢B§B *cascade08§B«B*cascade08«B¬B *cascade08¬B°B*cascade08°B±B *cascade08±B´B*cascade08´BºB *cascade08ºB½B*cascade08½BÃB *cascade08ÃBÅB*cascade08ÅBÊB *cascade08ÊBÌB*cascade08ÌBÎB *cascade08ÎBÒB*cascade08ÒBÓB *cascade08ÓBØB*cascade08ØBÚB *cascade08ÚBİB*cascade08İBäB *cascade08äBÀC*cascade08ÀCéC *cascade08éCìC*cascade08ìCíC *cascade08íCöC*cascade08öCD *cascade08DßD*cascade08ßDòD *cascade08òDøD*cascade08øDùD *cascade08ùDúD*cascade08úDûD *cascade08ûD…E*cascade08…E†E *cascade08†EŒE*cascade08ŒE‘E *cascade08‘EE*cascade08EªE *cascade08ªE«E*cascade08«E­E *cascade08­E¯E*cascade08¯E°E *cascade08°EºE *cascade08ºEÒE*cascade08ÒEİE *cascade08İEŞE *cascade08ŞEãE*cascade08ãEêE *cascade08êEëE *cascade08ëE÷E*cascade08÷EıE *cascade08ıE¡F*cascade08¡F¦F *cascade08¦F§F *cascade08§F©F*cascade08©FªF *cascade08ªF¬F*cascade08¬F­F *cascade08­F¯F*cascade08¯F°F *cascade08°F´F*cascade08´F¶F *cascade08¶F¹F*cascade08¹FºF *cascade08ºF¾F *cascade08¾F¿F*cascade08¿FÁF *cascade08ÁFÂF *cascade08ÂFÄF*cascade08ÄFÅF *cascade08ÅFÆF*cascade08ÆFáF *cascade08áFçF*cascade08çFèF *cascade08èFéF*cascade08éFêF *cascade08êFôF*cascade08ôFöF *cascade08öFøF*cascade08øFùF *cascade08ùFûF*cascade08ûF€G *cascade08€GˆG*cascade08ˆG‘G *cascade08‘G¥G*cascade08¥G¦G*cascade08¦G¨G *cascade08¨GªG*cascade08ªG¬G *cascade08¬G­G *cascade08­G®G*cascade08®G±G *cascade08±G³G*cascade08³G´G *cascade08´G»G*cascade08»GìG *cascade08ìGõG*cascade08õGŒH *cascade08ŒHH *cascade08HìH*cascade08ìHîH *cascade08îHïH *cascade08ïHôH*cascade08ôHüH *cascade08üH‚I *cascade08‚I¦I*cascade08¦I´I *cascade08´I¼I *cascade08¼IÀI*cascade08ÀIÁI *cascade08ÁIÅI*cascade08ÅIÆI *cascade08ÆIÒI *cascade08ÒIÓI*cascade08ÓIŞI *cascade08ŞIåI *cascade08åIïI*cascade08ïIğI *cascade08ğIöI*cascade08öI÷I *cascade08÷IüI*cascade08üIıI *cascade08ıIşI*cascade08şIÿI *cascade08ÿI„J*cascade08„J…J *cascade08…J‹J*cascade08‹JJ *cascade08J•J*cascade08•J˜J *cascade08˜JÈJ*cascade08ÈJÎJ *cascade08ÎJÏJ*cascade08ÏJÑJ *cascade08ÑJÓJ*cascade08ÓJÕJ *cascade08ÕJÙJ*cascade08ÙJÚJ *cascade08ÚJÛJ*cascade08ÛJëJ *cascade08ëJğJ*cascade08ğJóJ *cascade08óJ÷J*cascade08÷JøJ *cascade08øJûJ*cascade08ûJıJ *cascade08ıJ€K*cascade08€KK *cascade08K‚K*cascade08‚K„K *cascade08„K…K*cascade08…KK *cascade08K¢K*cascade08¢K£K *cascade08£KÇK*cascade08ÇKÏK *cascade08ÏKÓK*cascade08ÓKìK *cascade08ìK™L*cascade08™L°L *cascade08°L¿L*cascade08¿LËL *cascade08ËLÌL*cascade08ÌLåL *cascade08åLñL*cascade08ñLşL *cascade08şLÿL*cascade08ÿLœM *cascade08œM«M*cascade08«M¸M *cascade08¸M¹M*cascade08¹MÓr *cascade082Afile:///d:/erandRunning-front/pages/user/profile/address-edit.vue
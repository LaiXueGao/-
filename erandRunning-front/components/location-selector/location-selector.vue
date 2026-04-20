<template>
  <view class="location-selector" @click="handleLocationClick">
    <text class="location-icon">📍</text>
    <text class="location-text">{{ currentAddress || '定位中...' }}</text>
    <text class="location-arrow">▼</text>
  </view>
</template>

<script>
import campusApi from '@/api/campus.js';

export default {
  name: 'LocationSelector',
  data() {
    return {
      currentAddress: '',
      latitude: '',
      longitude: '',
      campusId: null
    };
  },
  mounted() {
    this.initLocation();
  },
  methods: {
    // 初始化定位
    initLocation() {
      // 1. 尝试从本地缓存获取
      const savedLocation = uni.getStorageSync('userLocation');
      if (savedLocation && savedLocation.addressName) {
        this.currentAddress = savedLocation.addressName;
        this.latitude = savedLocation.latitude;
        this.longitude = savedLocation.longitude;
        this.campusId = savedLocation.campusId;
        return;
      }

      // 2. 首次进入，自动获取经纬度
      uni.getLocation({
        type: 'gcj02',
        success: (res) => {
          this.latitude = res.latitude;
          this.longitude = res.longitude;
          
          // 获取经纬度后，向后端请求匹配所属校区
          this.matchCampus(res.latitude, res.longitude);
        },
        fail: (err) => {
          console.error('获取位置失败', err);
          this.currentAddress = '定位失败，请点击重试';
        }
      });
    },



    // 点击组件：打开地图选择位置
    handleLocationClick() {
      uni.authorize({
          scope: 'scope.userLocation',
          success: () => {
              this.chooseNewLocation();
          },
          fail: () => {
              uni.showModal({
                  title: '提示',
                  content: '您拒绝了定位权限，请在设置中开启',
                  confirmText: '去设置',
                  success: (res) => {
                      if (res.confirm) {
                          uni.openSetting();
                      }
                  }
              });
          }
      });
    },

    // 调用地图选点
    chooseNewLocation() {
        uni.chooseLocation({
            success: (res) => {
                if(res.name) {
                     // 优先使用用户在地图上选取的名称更新视图（提升体验）
                     this.updateLocationState(res.name, res.latitude, res.longitude);
                     
                     // 调用后端API：根据用户新选的地址，匹配/判断是否在服务校区范围内
                     this.matchCampus(res.latitude, res.longitude, res.name);
                }
            }
        });
    },

    // 将地址信息更新到视图并存入全局/缓存
    updateLocationState(addressName, lat, lng, campusId = null) {
        this.currentAddress = addressName;
        this.latitude = lat;
        this.longitude = lng;
        if(campusId) this.campusId = campusId;

        const locationData = { addressName, latitude: lat, longitude: lng, campusId: this.campusId };
        
        // 1. 存入本地缓存，其他页面（如首页、下单页、外卖页）可以直接读取
        uni.setStorageSync('userLocation', locationData);
        
        // 2. (可选) 放到 Vuex/Pinia 全局状态
        // this.$store.commit('SET_LOCATION', locationData);
    },
    // 核心API调用：根据经纬度匹配当前校区
    matchCampus(lat, lng, chooseName = null) {
        campusApi.matchCampus(lat, lng).then(res => {
            // 后端匹配成功
            if (res && res.campusName) {
                // 如果用户手动选了地点名字(chooseName)，优先展示他选的详细名字，但校区归属使用后端的 campusId
                const finalName = chooseName || res.campusName;
                this.updateLocationState(finalName, lat, lng, res.campusId);
                
                // 通知父组件位置及校区已改变
                this.$emit('locationChange', {
                     addressName: finalName,
                     latitude: lat,
                     longitude: lng,
                     campusId: res.campusId
                });
            } else {
                uni.showToast({ title: '当前位置不在服务范围内', icon: 'none' });
                // 即便不在范围内，仍更新坐标以防万一
                if (chooseName) {
                    this.updateLocationState(chooseName, lat, lng, null);
                }
            }
        }).catch(err => {
            console.error('匹配校区失败:', err);
            // 失败时 fallback
            if (chooseName) {
                this.updateLocationState(chooseName, lat, lng, null);
                this.$emit('locationChange', { addressName: chooseName, latitude: lat, longitude: lng, campusId: null });
            } else {
                this.currentAddress = '未知服务区';
            }
        });
    }
  }
};
</script>

<style scoped>
.location-selector {
  display: flex;
  align-items: center;
  background-color: rgba(0, 0, 0, 0.04);
  padding: 6px 12px;
  border-radius: 20px;
  cursor: pointer;
}
.location-icon {
  font-size: 16px;
  margin-right: 4px;
}
.location-text {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  max-width: 140px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.location-arrow {
  font-size: 10px;
  margin-left: 6px;
  color: #999;
}
</style>

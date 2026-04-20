# 优惠券弹窗和重量输入修复说明

## 🐛 修复的问题

### 问题1: 优惠券弹窗下方被遮挡
**现象**: 优惠券列表底部内容和确认按钮被遮挡，无法点击

**原因**:
- 弹窗高度设置为70vh，内容太多时会超出
- 没有处理底部安全区域
- coupon-list没有设置overflow-y: auto

**解决方案**:
1. ✅ 增加弹窗高度：70vh → 80vh
2. ✅ 优化flex布局:
   - header和confirm设置`flex-shrink: 0`固定
   - coupon-list设置`overflow-y: auto`可滚动
3. ✅ 添加底部安全区域：`padding-bottom: env(safe-area-inset-bottom)`
4. ✅ 增加coupon-list的padding-bottom: 20px

---

### 问题2: 物品重量改为用户输入
**需求**: 从选择器改为输入框，单位使用kg

**实现**:
1. ✅ 移除Picker选择器
2. ✅ 添加数字输入框
3. ✅ 显示kg单位

---

## 🎯 具体改进

### 1️⃣ 优惠券弹窗优化

#### 布局结构
```
┌─────────────────────────┐
│ Header (固定)            │ ← flex-shrink: 0
├─────────────────────────┤
│ Coupon List (可滚动)    │ ← flex: 1, overflow-y: auto
│   - 优惠券1              │
│   - 优惠券2              │
│   - 优惠券3              │
│   - ...                  │
│   - 不使用优惠券         │
│ (padding-bottom: 20px)   │
├─────────────────────────┤
│ Confirm Button (固定)    │ ← flex-shrink: 0
└─────────────────────────┘
  + safe-area-inset-bottom
```

#### 样式改进
```css
.coupon-popup-content {
  max-height: 80vh;  /* 70vh → 80vh */
  padding-bottom: env(safe-area-inset-bottom);
}

.coupon-header,
.coupon-confirm {
  flex-shrink: 0;  /* 不被压缩 */
}

.coupon-list {
  flex: 1;  /* 占据剩余空间 */
  overflow-y: auto;  /* 可滚动 */
  padding-bottom: 20px;  /* 底部留白 */
}

.coupon-item:active {
  transform: scale(0.98);  /* 点击反馈 */
}
```

---

### 2️⃣ 物品重量输入框

#### 组件结构
```vue
<view class="setting-value weight-input-wrapper">
  <input 
    class="weight-input" 
    type="digit" 
    placeholder="请输入" 
    v-model="weight"
    @input="onWeightInput"
  />
  <text class="weight-unit">kg</text>
</view>
```

#### 输入验证
```javascript
onWeightInput(e) {
  let value = e.detail.value;
  
  // 1. 只允许数字和小数点
  value = value.replace(/[^\d.]/g, '');
  
  // 2. 只保留一个小数点
  const parts = value.split('.');
  if (parts.length > 2) {
    value = parts[0] + '.' + parts.slice(1).join('');
  }
  
  // 3. 限制最多2位小数
  if (parts.length === 2 && parts[1].length > 2) {
    value = parts[0] + '.' + parts[1].substring(0, 2);
  }
  
  // 4. 限制最大值100kg
  if (parseFloat(value) > 100) {
    value = '100';
  }
  
  this.weight = value;
  this.calculateFee();  // 自动计算费用
}
```

#### 样式设计
```css
.weight-input-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.weight-input {
  flex: 1;
  text-align: right;  /* 右对齐 */
  font-size: 14px;
  color: #333333;
  min-width: 60px;
}

.weight-unit {
  font-size: 14px;
  color: #666666;
  min-width: 20px;
}
```

---

## 💰 费用计算逻辑

### 基于kg重量的阶梯计费

```javascript
calculateFee() {
  let baseFee = 8;  // 基础费用
  
  if (this.weight) {
    const weightKg = parseFloat(this.weight);
    if (!isNaN(weightKg) && weightKg > 0) {
      // 阶梯计费规则：
      // 0-5kg: 基础价格 (¥8)
      // 5-10kg: 基础价格 + 每kg ¥1
      // 10-20kg: 基础价格 + ¥5 + 每超出kg ¥1
      // 20kg+: 基础价格 + ¥15 + 每超出kg ¥1
      
      if (weightKg <= 5) {
        // 不加价
      } else if (weightKg <= 10) {
        baseFee += Math.ceil((weightKg - 5) * 1);
      } else if (weightKg <= 20) {
        baseFee += 5 + Math.ceil((weightKg - 10) * 1);
      } else {
        baseFee += 5 + 10 + Math.ceil((weightKg - 20) * 1);
      }
    }
  }
  
  this.fee = baseFee;
  this.calculateFinalPrice();
}
```

### 费用计算示例

| 重量 | 计算公式 | 配送费 |
|------|---------|--------|
| 3kg | 基础价格 | ¥8 |
| 5kg | 基础价格 | ¥8 |
| 7kg | 8 + (7-5)*1 = 8 + 2 | ¥10 |
| 10kg | 8 + (10-5)*1 = 8 + 5 | ¥13 |
| 15kg | 8 + 5 + (15-10)*1 = 8 + 10 | ¥18 |
| 20kg | 8 + 5 + (20-10)*1 = 8 + 15 | ¥23 |
| 25kg | 8 + 5 + 10 + (25-20)*1 = 8 + 20 | ¥28 |

---

## 🎨 用户体验提升

### 优惠券选择
**之前**:
- ❌ 弹窗太小，内容被遮挡
- ❌ 无法滚动到底部
- ❌ 确认按钮看不到

**现在**:
- ✅ 弹窗高度充足 (80vh)
- ✅ 列表可以完整滚动
- ✅ 确认按钮始终可见
- ✅ 点击优惠券有缩放反馈
- ✅ 底部安全区域适配

### 物品重量输入
**之前**:
- ❌ 只能选择固定的重量范围
- ❌ 不够灵活
- ❌ 单位是"斤"

**现在**:
- ✅ 用户自由输入精确重量
- ✅ 支持小数（最多2位）
- ✅ 自动验证输入格式
- ✅ 限制最大值100kg
- ✅ 实时计算费用
- ✅ 标准单位"kg"

---

## 🔧 技术细节

### CSS Flexbox布局

```css
/* 弹窗容器 */
.coupon-popup-content {
  display: flex;
  flex-direction: column;
  max-height: 80vh;
}

/* 固定头部 */
.coupon-header {
  flex-shrink: 0;  /* 不会被压缩 */
}

/* 可滚动列表 */
.coupon-list {
  flex: 1;  /* 占据剩余空间 */
  overflow-y: auto;  /* 超出滚动 */
}

/* 固定底部 */
.coupon-confirm {
  flex-shrink: 0;  /* 不会被压缩 */
}
```

### 输入框类型

```vue
<input 
  type="digit"  <!-- 数字键盘 -->
  placeholder="请输入"
  v-model="weight"
  @input="onWeightInput"
/>
```

**type="digit"**:
- 移动端会弹出数字键盘
- 但仍允许输入小数点
- 比number类型更灵活

---

## ✅ 修复验证

### 优惠券弹窗
- [x] 可以看到所有优惠券
- [x] 可以滚动到底部
- [x] 可以看到并点击确认按钮
- [x] 点击优惠券有视觉反馈
- [x] 底部不会被遮挡

### 物品重量
- [x] 可以输入整数
- [x] 可以输入小数
- [x] 自动限制2位小数
- [x] 输入后自动计算费用
- [x] 显示kg单位

---

## 📊 改进对比

| 项目 | 修复前 | 修复后 | 提升 |
|------|--------|--------|------|
| 优惠券弹窗高度 | 70vh | 80vh | ⭐⭐⭐⭐ |
| 优惠券列表滚动 | 无 | 有 | ⭐⭐⭐⭐⭐ |
| 确认按钮可见性 | 被遮挡 | 始终可见 | ⭐⭐⭐⭐⭐ |
| 重量输入方式 | 固定选项 | 自由输入 | ⭐⭐⭐⭐⭐ |
| 重量精度 | 范围模糊 | 精确到0.01kg | ⭐⭐⭐⭐ |
| 费用计算 | 固定档位 | 精确按kg | ⭐⭐⭐⭐⭐ |

---

## 🎉 总结

**修复内容**:
1. ✅ 优惠券弹窗高度从70vh增加到80vh
2. ✅ 添加列表滚动功能
3. ✅ 修复底部安全区域
4. ✅ 物品重量改为输入框
5. ✅ 支持kg单位和小数输入
6. ✅ 优化费用计算逻辑

**体验提升**:
- 优惠券选择更流畅，不会被遮挡
- 重量输入更精确，符合实际需求
- 费用计算更准确，按实际重量计费

---

**修复日期**: 2025-11-19  
**版本**: v2.2  
**类型**: Bug修复 + 功能优化

# 微信小程序配置说明

## ⚠️ webapi_getwxaasyncsecinfo 错误解决方案

### 问题原因
该错误是由于微信小程序缺少必要的权限配置和域名白名单配置导致的。

---

## 🔧 解决步骤

### 步骤1: manifest.json 配置（已完成✅）

已在 `manifest.json` 中添加了以下配置：

```json
"mp-weixin": {
  "permission": {
    "scope.userLocation": {
      "desc": "您的位置信息将用于选择取件和送达地址"
    }
  },
  "requiredPrivateInfos": [
    "getLocation",
    "chooseLocation", 
    "chooseAddress"
  ],
  "requiredBackgroundModes": ["location"]
}
```

### 步骤2: 微信开发者工具配置（需手动操作）

#### 2.1 添加服务器域名白名单

在微信公众平台配置以下域名（或在开发工具中关闭域名校验）：

**request合法域名**（必须添加）：
```
https://restapi.amap.com
```

**配置路径**：
1. 登录 [微信公众平台](https://mp.weixin.qq.com/)
2. 进入"开发" → "开发管理" → "开发设置"
3. 找到"服务器域名"
4. 在"request合法域名"中添加：`https://restapi.amap.com`
5. 点击"保存并提交"

#### 2.2 开发者工具临时方案（开发阶段）

如果暂时无法配置域名白名单，可以在微信开发者工具中：

1. 点击右上角"详情"
2. 在"本地设置"中勾选：
   - ☑️ **不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书**
   - ☑️ **不校验安全域名、TLS 版本以及 HTTPS 证书**

> ⚠️ 注意：这只适用于开发阶段，正式发布时必须配置域名白名单

### 步骤3: 授权位置权限

首次运行时会弹出位置授权提示，用户需要点击"允许"。

如果用户点击了"拒绝"，可以通过以下方式重新授权：
1. 删除小程序
2. 重新打开
3. 点击"允许"授权位置权限

---

## 📱 小程序隐私保护指引配置

### 在微信公众平台配置隐私保护指引

1. 登录微信公众平台
2. 进入"设置" → "基本设置" → "隐私保护指引"
3. 点击"编辑"
4. 添加以下内容：

**收集的用户信息**：
- ☑️ 位置信息
  - 用途：用于选择取件和送达地址，提供配送服务

**选择的隐私接口**：
- ☑️ getLocation - 获取当前的地理位置
- ☑️ chooseLocation - 打开地图选择位置
- ☑️ chooseAddress - 获取用户收货地址

5. 保存后发布

---

## 🔐 AppID 配置

### 配置小程序 AppID

在 `manifest.json` 中：

```json
"mp-weixin": {
  "appid": "你的小程序AppID",  // 替换为实际的AppID
  ...
}
```

如果是测试阶段，可以使用微信开发者工具的**测试号**：
1. 打开微信开发者工具
2. 点击工具栏"工具" → "项目详情"
3. 会显示一个测试 AppID

---

## 🌐 高德地图 API 配置

### 检查 API Key

在 `pages/user/order/create.vue` 中已配置：

```javascript
AMAP_KEY: '8ded14ca2e284503f544435172180a7a',
AMAP_WEB_KEY: '8ded14ca2e284503f544435172180a7a'
```

### 高德开放平台配置

1. 登录 [高德开放平台](https://console.amap.com/)
2. 进入"应用管理" → "我的应用"
3. 找到对应的Key，点击"设置"
4. 在"安全密钥"中添加微信小程序的 AppID

---

## ✅ 完整检查清单

请按顺序检查以下配置：

### 必须配置项
- [ ] manifest.json 中添加位置权限配置 ✅（已完成）
- [ ] 微信公众平台添加域名白名单 `https://restapi.amap.com`
- [ ] 微信公众平台配置隐私保护指引
- [ ] 配置小程序 AppID

### 可选配置项（开发阶段）
- [ ] 开发工具中关闭域名校验（临时方案）
- [ ] 使用测试号 AppID

---

## 🐛 常见问题

### Q1: 仍然报错 webapi_getwxaasyncsecinfo:fail
**解决方案**：
1. 检查是否在开发工具中关闭了"不校验合法域名"
2. 清除缓存并重新编译
3. 重启微信开发者工具

### Q2: 位置授权被拒绝
**解决方案**：
1. 删除小程序
2. 重新打开并授权

### Q3: 地图搜索无结果
**解决方案**：
1. 检查高德API Key是否正确
2. 检查域名白名单是否配置
3. 查看控制台网络请求是否成功

### Q4: Cannot read property 'split' of undefined
**解决方案**：
代码中已添加了保护性检查：
```javascript
if (!result.location) {
  // 处理location为空的情况
  return;
}
```

---

## 📞 技术支持

如果遇到其他问题：

1. **微信小程序文档**: https://developers.weixin.qq.com/miniprogram/dev/
2. **高德地图文档**: https://lbs.amap.com/api/webservice/summary
3. **uni-app文档**: https://uniapp.dcloud.net.cn/

---

## 🎯 快速开始（推荐）

**开发阶段最快的解决方案**：

1. ✅ 打开微信开发者工具
2. ✅ 点击右上角"详情"
3. ✅ 勾选"不校验合法域名..."
4. ✅ 重新编译项目
5. ✅ 点击"允许"位置权限授权

这样就可以立即开始开发了！正式发布时再配置域名白名单即可。

---

**更新时间**: 2025-11-19  
**适用版本**: uni-app + 微信小程序  
**状态**: ✅ 已测试

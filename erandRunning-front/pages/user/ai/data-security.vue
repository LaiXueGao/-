<template>
  <view class="data-security-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="数据安全"
    ></uni-nav-bar>
    
    <!-- 内容区域 -->
    <view class="content-container">
      <!-- 安全概述 -->
      <view class="security-overview">
        <view class="overview-title">数据安全概述</view>
        <view class="overview-content">
          <p>E跑腿AI助手高度重视用户数据安全，我们采用业界领先的安全技术和严格的管理措施，确保您的个人信息和数据得到充分保护。我们承诺：</p>
          <ul>
            <li>严格遵守相关法律法规，保护您的个人信息</li>
            <li>采用先进的安全技术，防止数据泄露、篡改和丢失</li>
            <li>限制内部人员访问权限，防止内部数据滥用</li>
            <li>定期进行安全评估和漏洞修复，持续提升安全防护能力</li>
          </ul>
        </view>
      </view>
      
      <!-- 数据收集与使用 -->
      <view class="security-section">
        <view class="section-title">数据收集与使用</view>
        <view class="section-content">
          <view class="security-item">
            <view class="item-title">数据收集原则</view>
            <view class="item-desc">我们遵循最小必要原则，仅收集与服务功能相关的必要数据，并在收集前明确告知您收集目的和使用范围。</view>
          </view>
          
          <view class="security-item">
            <view class="item-title">数据使用范围</view>
            <view class="item-desc">收集的数据仅用于提供AI助手服务、优化用户体验和保障服务安全，未经您的同意，不会用于其他目的。</view>
          </view>
          
          <view class="security-item">
            <view class="item-title">数据存储期限</view>
            <view class="item-desc">我们仅在必要期限内保存您的数据，超出保存期限的数据将被安全删除或匿名化处理。</view>
          </view>
        </view>
      </view>
      
      <!-- 数据保护措施 -->
      <view class="security-section">
        <view class="section-title">数据保护措施</view>
        <view class="section-content">
          <view class="security-item">
            <view class="item-title">传输安全</view>
            <view class="item-desc">所有数据传输均采用SSL/TLS加密协议，确保数据在传输过程中的安全性。</view>
          </view>
          
          <view class="security-item">
            <view class="item-title">存储安全</view>
            <view class="item-desc">敏感数据采用加密存储，访问权限严格控制，确保数据在存储过程中的安全性。</view>
          </view>
          
          <view class="security-item">
            <view class="item-title">访问控制</view>
            <view class="item-desc">实施严格的访问控制策略，仅授权必要人员访问必要数据，并记录所有访问日志。</view>
          </view>
          
          <view class="security-item">
            <view class="item-title">安全审计</view>
            <view class="item-desc">定期进行安全审计和漏洞扫描，及时发现和修复安全漏洞，持续提升安全防护能力。</view>
          </view>
        </view>
      </view>
      
      <!-- 第三方服务安全 -->
      <view class="security-section">
        <view class="section-title">第三方服务安全</view>
        <view class="section-content">
          <view class="security-item">
            <view class="item-title">第三方评估</view>
            <view class="item-desc">我们对所有第三方服务提供商进行严格的安全评估，确保其安全标准符合我们的要求。</view>
          </view>
          
          <view class="security-item">
            <view class="item-title">数据传输协议</view>
            <view class="item-desc">与第三方服务提供商签订严格的数据传输协议，明确数据安全责任和义务。</view>
          </view>
          
          <view class="security-item">
            <view class="item-title">持续监控</view>
            <view class="item-desc">持续监控第三方服务的安全状况，及时发现和处理潜在的安全风险。</view>
          </view>
        </view>
      </view>
      
      <!-- 用户权利与控制 -->
      <view class="security-section">
        <view class="section-title">用户权利与控制</view>
        <view class="section-content">
          <view class="security-item">
            <view class="item-title">访问权</view>
            <view class="item-desc">您有权访问我们收集的关于您的个人信息，了解数据收集和使用情况。</view>
          </view>
          
          <view class="security-item">
            <view class="item-title">更正权</view>
            <view class="item-desc">如发现您的个人信息有误，您有权要求我们进行更正。</view>
          </view>
          
          <view class="security-item">
            <view class="item-title">删除权</view>
            <view class="item-desc">在特定情况下，您有权要求我们删除您的个人信息。</view>
          </view>
          
          <view class="security-item">
            <view class="item-title">撤回同意</view>
            <view class="item-desc">您有权随时撤回对个人信息处理的同意，但撤回同意不影响撤回前基于您的同意已进行的个人信息处理活动的效力。</view>
          </view>
          
          <view class="security-item">
            <view class="item-title">数据导出</view>
            <view class="item-desc">您有权要求我们以结构化、通用化和机器可读的格式提供您的个人信息。</view>
          </view>
        </view>
      </view>
      
      <!-- 安全事件响应 -->
      <view class="security-section">
        <view class="section-title">安全事件响应</view>
        <view class="section-content">
          <view class="security-item">
            <view class="item-title">事件监测</view>
            <view class="item-desc">我们建立了7×24小时的安全事件监测系统，及时发现和识别潜在的安全威胁。</view>
          </view>
          
          <view class="security-item">
            <view class="item-title">应急响应</view>
            <view class="item-desc">制定了完善的安全事件应急响应预案，确保在发生安全事件时能够快速、有效地进行处置。</view>
          </view>
          
          <view class="security-item">
            <view class="item-title">事件通知</view>
            <view class="item-desc">如发生可能影响您个人信息安全的安全事件，我们将根据法律法规要求及时通知您。</view>
          </view>
        </view>
      </view>
      
      <!-- 联系我们 -->
      <view class="contact-section">
        <view class="section-title">联系我们</view>
        <view class="section-content">
          <p>如果您对我们的数据安全措施有任何疑问或建议，或认为您的个人信息安全受到威胁，请通过以下方式联系我们：</p>
          <view class="contact-list">
            <view class="contact-item">
              <view class="contact-label">安全邮箱：</view>
              <view class="contact-value">security@erandrunning.com</view>
            </view>
            <view class="contact-item">
              <view class="contact-label">客服电话：</view>
              <view class="contact-value">400-888-8888</view>
            </view>
            <view class="contact-item">
              <view class="contact-label">联系地址：</view>
              <view class="contact-value">北京市海淀区中关村科技园E跑腿大厦</view>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      
    }
  },
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack()
    }
  }
}
</script>

<style lang="scss" scoped>
.data-security-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 40rpx;
}

.content-container {
  padding: 100rpx 30rpx 30rpx;
}

.security-overview {
  background-color: #fff;
  border-radius: 16rpx;
  padding: 40rpx;
  margin-bottom: 20rpx;
  
  .overview-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 20rpx;
    display: flex;
    align-items: center;
    
    &::before {
      content: '';
      width: 8rpx;
      height: 32rpx;
      background-color: #007aff;
      border-radius: 4rpx;
      margin-right: 15rpx;
    }
  }
  
  .overview-content {
    font-size: 28rpx;
    color: #333;
    line-height: 1.8;
    
    p {
      margin-bottom: 20rpx;
    }
    
    ul {
      padding-left: 40rpx;
      
      li {
        margin-bottom: 10rpx;
        
        &:last-child {
          margin-bottom: 0;
        }
      }
    }
  }
}

.security-section {
  background-color: #fff;
  border-radius: 16rpx;
  padding: 40rpx;
  margin-bottom: 20rpx;
  
  .section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 30rpx;
    display: flex;
    align-items: center;
    
    &::before {
      content: '';
      width: 8rpx;
      height: 32rpx;
      background-color: #007aff;
      border-radius: 4rpx;
      margin-right: 15rpx;
    }
  }
  
  .section-content {
    .security-item {
      margin-bottom: 30rpx;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .item-title {
        font-size: 30rpx;
        font-weight: bold;
        color: #333;
        margin-bottom: 15rpx;
        display: flex;
        align-items: center;
        
        &::before {
          content: '';
          width: 12rpx;
          height: 12rpx;
          background-color: #007aff;
          border-radius: 50%;
          margin-right: 15rpx;
        }
      }
      
      .item-desc {
        font-size: 28rpx;
        color: #333;
        line-height: 1.8;
        padding-left: 27rpx;
      }
    }
  }
}

.contact-section {
  background-color: #fff;
  border-radius: 16rpx;
  padding: 40rpx;
  
  .section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 30rpx;
    display: flex;
    align-items: center;
    
    &::before {
      content: '';
      width: 8rpx;
      height: 32rpx;
      background-color: #007aff;
      border-radius: 4rpx;
      margin-right: 15rpx;
    }
  }
  
  .section-content {
    font-size: 28rpx;
    color: #333;
    line-height: 1.8;
    
    p {
      margin-bottom: 20rpx;
    }
    
    .contact-list {
      .contact-item {
        display: flex;
        margin-bottom: 15rpx;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .contact-label {
          width: 160rpx;
          flex-shrink: 0;
          color: #666;
        }
        
        .contact-value {
          flex: 1;
          color: #333;
        }
      }
    }
  }
}
</style>
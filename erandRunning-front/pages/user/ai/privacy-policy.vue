<template>
  <view class="privacy-policy-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="隐私政策"
    ></uni-nav-bar>
    
    <!-- 内容区域 -->
    <view class="content-container">
      <!-- 更新日期 -->
      <view class="update-date">
        最后更新日期：2023年6月20日
      </view>
      
      <!-- 政策内容 -->
      <view class="policy-content">
        <view class="section">
          <view class="section-title">引言</view>
          <view class="section-content">
            <p>E跑腿（以下简称"我们"）深知个人信息对您的重要性，并会尽全力保护您的个人信息安全可靠。我们致力于维持您对我们的信任，恪守以下原则，保护您的个人信息：权责一致原则、目的明确原则、选择同意原则、最少够用原则、确保安全原则、主体参与原则、公开透明原则等。同时，我们承诺，我们将按业界成熟的安全标准，采取相应的安全保护措施来保护您的个人信息。</p>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">一、我们如何收集和使用您的个人信息</view>
          <view class="section-content">
            <p>我们会遵循正当、合法、必要的原则，仅为实现产品功能，向您提供服务之目的，收集和使用您的个人信息。</p>
            <h4>1.1 我们收集的个人信息</h4>
            <p>在您使用E跑腿AI助手服务时，我们需要/可能需要收集和使用的您的个人信息包括如下：</p>
            <ul>
              <li>账户信息：包括手机号码、邮箱、昵称、头像等</li>
              <li>位置信息：包括您的当前位置、常用地址等</li>
              <li>设备信息：包括设备型号、操作系统、设备标识符等</li>
              <li>使用记录：包括您的搜索记录、浏览记录、订单记录等</li>
              <li>对话记录：包括您与AI助手的对话内容</li>
              <li>语音信息：包括您通过语音输入的音频内容</li>
            </ul>
            
            <h4>1.2 我们如何使用您的个人信息</h4>
            <p>我们出于本政策所述的以下目的，收集和使用您的个人信息：</p>
            <ul>
              <li>提供AI助手服务：处理您的请求，提供相应的回复和建议</li>
              <li>优化服务质量：分析使用数据，改进产品功能和用户体验</li>
              <li>安全保障：验证身份，预防欺诈，保护账户安全</li>
              <li>客户服务：处理您的咨询、投诉和建议</li>
              <li>个性化推荐：根据您的使用习惯，提供个性化的服务推荐</li>
            </ul>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">二、我们如何使用Cookie和同类技术</view>
          <view class="section-content">
            <p>为确保应用正常运转，我们会在您的设备上存储小型数据文件，这些文件被称为Cookie。Cookie通常包含标识符、站点名称以及一些号码和字符。借助于Cookie，网站能够存储您的偏好等数据。</p>
            <p>我们使用Cookie是为了提升您使用服务的体验，用于以下用途：</p>
            <ul>
              <li>记住您的身份，帮助您快速登录</li>
              <li>分析应用使用情况，优化产品体验</li>
              <li>提供个性化内容和服务</li>
            </ul>
            <p>您可以通过设备设置拒绝或管理Cookie。但请注意，如果停用Cookie，您可能无法享受最佳的服务体验，某些服务也可能无法正常使用。</p>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">三、我们如何共享、转让、公开披露您的个人信息</view>
          <view class="section-content">
            <h4>3.1 共享</h4>
            <p>我们不会向其他任何公司、组织和个人分享您的个人信息，但以下情况除外：</p>
            <ul>
              <li>在获取明确同意的情况下分享</li>
              <li>根据法律法规、法律程序的要求</li>
              <li>在涉及合并、收购或破产清算时</li>
              <li>与关联公司共享：我们可能会与我们的关联公司共享您的个人信息，但我们只会共享必要的个人信息，且受本隐私政策中所声明目的的约束</li>
            </ul>
            
            <h4>3.2 转让</h4>
            <p>随着我们业务的发展，我们有可能进行合并、收购、资产转让或类似的交易，您的个人信息有可能作为此类交易的一部分而被转移。我们会要求新的持有您个人信息的公司、组织继续受本隐私政策的约束，否则，我们将要求该公司、组织重新向您征求授权同意。</p>
            
            <h4>3.3 公开披露</h4>
            <p>我们仅会在以下情况下，公开披露您的个人信息：</p>
            <ul>
              <li>获得您明确同意后</li>
              <li>基于法律法规的披露</li>
            </ul>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">四、我们如何保护您的个人信息</view>
          <view class="section-content">
            <p>我们已使用符合业界标准的安全防护措施保护您提供的个人信息，防止数据遭到未经授权访问、公开披露、使用、修改、损坏或丢失。我们会采取一切合理可行的措施，保护您的个人信息。</p>
            <h4>4.1 数据安全措施</h4>
            <ul>
              <li>使用SSL加密技术保障数据传输安全</li>
              <li>采用受信赖的云基础设施存储数据</li>
              <li>建立数据分类分级制度，对重要数据进行加密处理</li>
              <li>建立数据访问权限控制，防止未经授权的访问</li>
              <li>定期进行安全审计和漏洞扫描</li>
            </ul>
            
            <h4>4.2 安全事件处置</h4>
            <p>为应对个人信息泄露、损毁和丢失等可能出现的风险，我们制定了多项安全制度，明确安全事件、安全漏洞的分类分级标准及相应的处理流程。我们也为安全事件建立了专门的应急响应团队，按照安全事件处置规范要求，针对不同安全事件启动安全预案，进行止损、分析、定位、制定补救措施、联合相关部门进行溯源和打击。</p>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">五、您的权利</view>
          <view class="section-content">
            <p>按照中国相关的法律、法规、标准，以及其他国家、地区的通行做法，我们保障您对自己的个人信息行使以下权利：</p>
            <h4>5.1 访问您的个人信息</h4>
            <p>您有权访问您的个人信息，法律法规规定的例外情况除外。</p>
            
            <h4>5.2 更正您的个人信息</h4>
            <p>当您发现我们处理的关于您的个人信息有错误时，您有权要求我们做出更正。</p>
            
            <h4>5.3 删除您的个人信息</h4>
            <p>在以下情形中，您可以向我们提出删除个人信息的请求：</p>
            <ul>
              <li>如果我们处理个人信息的行为违反法律法规</li>
              <li>如果我们收集、使用您的个人信息，却未征得您的同意</li>
              <li>如果我们处理个人信息的行为违反了与您的约定</li>
              <li>如果您不再使用我们的产品或服务</li>
            </ul>
            
            <h4>5.4 改变您授权同意的范围</h4>
            <p>每个业务功能需要一些基本的个人信息才能得以完成。对于额外收集的个人信息的收集和使用，您可以随时给予或收回您的授权同意。</p>
            
            <h4>5.5 注销账户</h4>
            <p>您随时可注销此前注册的账户，在注销账户之后，我们将停止为您提供产品或服务，并依据您的要求，删除您的个人信息，法律法规另有规定的除外。</p>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">六、我们如何处理儿童的个人信息</view>
          <view class="section-content">
            <p>我们的产品、网站和服务主要面向成人。如果没有父母或监护人的同意，儿童不应创建自己的用户账户。</p>
            <p>对于经父母同意而收集儿童个人信息的情况，我们只会在受到法律允许、父母或监护人明确同意或者保护儿童所必要的情况下使用或公开披露此信息。</p>
            <p>尽管当地法律和习俗对儿童的定义不同，但我们将不满14周岁的任何人均视为儿童。</p>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">七、您的个人信息如何在全球范围转移</view>
          <view class="section-content">
            <p>原则上，我们在中华人民共和国境内收集和产生的个人信息，将存储在中华人民共和国境内。由于我们通过遍布全球的资源和服务器提供产品或服务，这意味着，在获得您的授权同意后，您的个人信息可能会被转移到您使用产品或服务所在国家/地区的境外管辖区，或者受到来自这些管辖区的访问。</p>
            <p>此类管辖区可能设有不同的数据保护法，甚至未设立相关法律。在此类情况下，我们会确保您的个人信息得到在中华人民共和国境内足够同等的保护。例如，我们会请求您对跨境转移个人信息的同意，或者在跨境数据转移之前实施数去标识化等安全举措。</p>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">八、本政策如何更新</view>
          <view class="section-content">
            <p>我们的隐私政策可能变更。未经您明确同意，我们不会削减您按照本隐私政策所应享有的权利。我们会在本页面上发布对本政策所做的任何变更。</p>
            <p>对于重大变更，我们还会提供更为显著的通知（包括对于某些服务，我们会通过电子邮件发送通知，说明隐私政策的具体变更内容）。</p>
            <p>本政策所指的重大变更包括但不限于：</p>
            <ul>
              <li>我们的服务模式发生重大变化</li>
              <li>个人信息共享、转让或公开披露的主要对象发生变化</li>
              <li>您参与个人信息处理方面的权利及其行使方式发生重大变化</li>
              <li>我们负责处理个人信息安全的责任部门、联络方式及投诉渠道发生变化时</li>
            </ul>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">九、如何联系我们</view>
          <view class="section-content">
            <p>如果您对本隐私政策有任何疑问、意见或建议，通过以下方式与我们联系：</p>
            <ul>
              <li>邮箱：privacy@erandrunning.com</li>
              <li>电话：400-888-8888</li>
              <li>地址：北京市海淀区中关村科技园E跑腿大厦</li>
            </ul>
            <p>一般情况下，我们将在15天内回复。如果您对我们的回复不满意，特别是我们的个人信息处理行为损害了您的合法权益，您还可以向网信、电信、公安及工商等监管部门进行投诉或举报。</p>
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
.privacy-policy-container {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding-bottom: 40rpx;
}

.content-container {
  padding: 100rpx 30rpx 30rpx;
}

.update-date {
  font-size: 26rpx;
  color: #999;
  text-align: right;
  margin-bottom: 30rpx;
}

.policy-content {
  background-color: #fff;
  border-radius: 16rpx;
  padding: 40rpx;
  
  .section {
    margin-bottom: 40rpx;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .section-title {
      font-size: 32rpx;
      font-weight: bold;
      color: #333;
      margin-bottom: 20rpx;
      line-height: 1.5;
    }
    
    .section-content {
      font-size: 28rpx;
      color: #333;
      line-height: 1.8;
      
      p {
        margin-bottom: 20rpx;
        
        &:last-child {
          margin-bottom: 0;
        }
      }
      
      h4 {
        font-size: 30rpx;
        font-weight: bold;
        color: #333;
        margin: 30rpx 0 15rpx;
      }
      
      ul {
        padding-left: 40rpx;
        margin-bottom: 20rpx;
        
        li {
          margin-bottom: 10rpx;
          
          &:last-child {
            margin-bottom: 0;
          }
        }
      }
    }
  }
}
</style>
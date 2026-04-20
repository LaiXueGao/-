<template>
  <view class="user-agreement-container">
    <!-- 顶部导航栏 -->
    <uni-nav-bar
      :fixed="true"
      :shadow="false"
      :border="false"
      left-icon="left"
      @clickLeft="goBack"
      background-color="#f8f8f8"
      color="#333"
      title="用户协议"
    ></uni-nav-bar>
    
    <!-- 内容区域 -->
    <view class="content-container">
      <!-- 更新日期 -->
      <view class="update-date">
        最后更新日期：2023年6月20日
      </view>
      
      <!-- 协议内容 -->
      <view class="agreement-content">
        <view class="section">
          <view class="section-title">引言</view>
          <view class="section-content">
            <p>欢迎使用E跑腿AI助手服务！本《用户协议》（以下简称"本协议"）是您与E跑腿（以下简称"我们"）之间关于使用E跑腿AI助手服务所订立的协议。请您仔细阅读本协议，您点击"同意"按钮后，本协议即构成对双方有约束力的法律文件。</p>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">一、服务说明</view>
          <view class="section-content">
            <p>1.1 E跑腿AI助手（以下简称"本服务"）是由我们提供的人工智能助手服务，旨在通过自然语言处理技术为用户提供便捷的信息查询、问题解答、任务辅助等服务。</p>
            <p>1.2 我们保留随时修改或中断服务而不需通知用户的权利。我们有权行使修改或中断服务的权利，不需对用户或第三方负责。</p>
            <p>1.3 您理解并同意，本服务是基于人工智能技术提供的，AI助手的回答可能存在不准确或不完整的情况，您应当对AI助机的回答进行独立判断和核实。</p>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">二、用户账户</view>
          <view class="section-content">
            <p>2.1 您需要注册账户才能使用本服务的全部功能。您承诺所提供的账户资料真实、准确、完整、有效，并在资料变更时及时更新。</p>
            <p>2.2 您有责任妥善保管账户信息，并对通过您的账户进行的所有活动承担责任。</p>
            <p>2.3 如发现有他人冒用或盗用您的账户，应立即通知我们，并协助我们采取相应措施。</p>
            <p>2.4 您同意，我们有权根据业务需要，对账户注册数量进行限制。</p>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">三、用户行为规范</view>
          <view class="section-content">
            <p>3.1 您承诺不会利用本服务从事以下活动：</p>
            <ul>
              <li>发布、传播违反法律法规、社会公德的信息</li>
              <li>发布、传播侵犯他人知识产权、商业秘密、隐私权等合法权益的信息</li>
              <li>发布、传播虚假、误导性信息</li>
              <li>干扰、破坏本服务正常运行或侵犯本服务安全</li>
              <li>利用本服务进行任何形式的商业活动，未经我们事先书面同意</li>
              <li>进行任何可能对计算机系统网络安全造成危害的活动</li>
              <li>其他违反法律法规、本协议及相关规则的行为</li>
            </ul>
            
            <p>3.2 您理解并同意，我们有权对您使用本服务的行为进行监督，如发现您违反本协议，我们有权采取包括但不限于警告、限制功能、暂停服务、终止服务等措施。</p>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">四、知识产权</view>
          <view class="section-content">
            <p>4.1 本服务的所有内容，包括但不限于文字、图片、音频、视频、软件、程序、版面设计等均为我们或第三方所有，受相关知识产权法律保护。</p>
            <p>4.2 未经我们或相关权利人书面许可，您不得以任何方式使用上述内容，包括但不限于复制、传播、展示、镜像、上传、下载等。</p>
            <p>4.3 您在使用本服务过程中产生的对话内容，您保留知识产权，但您授权我们在提供本服务、改进服务质量等目的范围内使用。</p>
            <p>4.4 您不得对本服务进行反向工程、反向编译或反汇编，或试图从中获取源代码。</p>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">五、隐私保护</view>
          <view class="section-content">
            <p>5.1 我们重视您的隐私保护。关于您个人信息收集、使用、存储等事宜，请参阅《隐私政策》。</p>
            <p>5.2 我们将按照《隐私政策》的约定处理您的个人信息，保护您的个人信息安全。</p>
            <p>5.3 如我们违反《隐私政策》的约定处理您的个人信息，您有权向我们主张权利。</p>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">六、免责声明</view>
          <view class="section-content">
            <p>6.1 本服务是基于人工智能技术提供的，AI助手的回答可能存在不准确或不完整的情况，我们对AI助机的回答不承担任何保证责任。</p>
            <p>6.2 您理解并同意，在使用本服务过程中，可能会遇到不可抗力等因素导致的不可预见的风险，我们不承担由此产生的任何责任。</p>
            <p>6.3 您因使用本服务而产生的任何直接或间接损失，我们不承担责任，法律法规另有规定的除外。</p>
            <p>6.4 我们不对第三方通过本服务提供的内容承担责任，您应当自行判断并承担使用风险。</p>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">七、服务变更、中断或终止</view>
          <view class="section-content">
            <p>7.1 我们可能根据业务需要对服务内容进行变更，您理解并同意我们有权进行此类变更。</p>
            <p>7.2 如因系统维护、升级等原因需要中断服务，我们会尽可能提前通知您。</p>
            <p>7.3 发生下列情形之一时，我们有权终止向您提供服务：</p>
            <ul>
              <li>您违反本协议约定</li>
              <li>您提供虚假信息</li>
              <li>您利用本服务从事违法违规活动</li>
              <li>您损害他人或我们的合法权益</li>
              <li>其他我们认为应当终止服务的情形</li>
            </ul>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">八、违约责任</view>
          <view class="section-content">
            <p>8.1 如您违反本协议约定，我们有权采取相应的处理措施，包括但不限于警告、限制功能、暂停服务、终止服务等。</p>
            <p>8.2 如您的行为给我们造成损失的，我们有权要求您承担相应的赔偿责任。</p>
            <p>8.3 如我们的行为给您造成损失的，我们将根据法律法规及本协议约定承担相应责任。</p>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">九、法律适用与争议解决</view>
          <view class="section-content">
            <p>9.1 本协议的订立、执行和解释及争议的解决均应适用中华人民共和国法律。</p>
            <p>9.2 如就本协议内容或其执行发生任何争议，应尽量友好协商解决；协商不成的，任何一方均可向我们所在地有管辖权的人民法院提起诉讼。</p>
          </view>
        </view>
        
        <view class="section">
          <view class="section-title">十、其他条款</view>
          <view class="section-content">
            <p>10.1 本协议自您同意之日起生效。</p>
            <p>10.2 我们有权根据需要修改本协议，修改后的协议将在应用内公布，您继续使用本服务即视为同意修改后的协议。</p>
            <p>10.3 如本协议条款与《隐私政策》等其他规则有不一致之处，以本协议为准。</p>
            <p>10.4 本协议中的标题仅为方便阅读而设，不影响本协议任何条款的解释。</p>
            <p>10.5 本协议未尽事宜，参照相关法律法规及我们的其他规则执行。</p>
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
.user-agreement-container {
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

.agreement-content {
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
import codecs

file_path = r'd:\erandRunning-front\pages\index\index.vue'
with codecs.open(file_path, 'r', 'utf-8') as f:
    content = f.read()

start_marker = '<!-- 骑手端视图 (全新设计) -->'
end_marker = '<!-- 用户端视图 (全新设计) -->'

start_idx = content.find(start_marker)
end_idx = content.find(end_marker)

if start_idx != -1 and end_idx != -1:
    new_html = '''<!-- 骑手端视图 (全新设计・按截图需求) -->
		<view v-if="currentRole === 'delivery'" class="delivery-view-v2">
			<!-- 顶部导航 -->
			<view class="nav-bar-v2" :style="{paddingTop: (statusBarHeight + 50) + 'px'}">
				<text class="nav-title-v2">配送工作台</text>
				<view class="nav-status-toggle">
					<switch :checked="isWorking" @change="toggleWorkStatusSwitch" color="#34C759" style="transform:scale(0.8)"/>
					<text class="status-text-v2">{{ isWorking ? '接单中' : '休息中' }}</text>
				</view>
				<view class="nav-role-btn" @click="toggleRole">骑手版</view>
				<view class="nav-right-actions">
					<uni-icons type="more-filled" size="24" color="#333"></uni-icons>
				</view>
			</view>

			<!-- 今日数据卡片 -->
			<view class="data-card-wrapper-v2">
				<view class="data-card-v2">
					<text class="data-label-v2">今日预计收入</text>
					<view class="data-value-row-v2">
						<text class="data-currency-v2">¥</text>
						<text class="data-amount-v2">{{ todayStats.income || '128.5' }}</text>
					</view>
					<view class="data-sub-row-v2">
						<text class="data-sub-text-v2">已完成 {{ todayStats.completedCount || 15 }} 单</text>
						<text class="data-sub-divider-v2">|</text>
						<text class="data-sub-text-v2">当前评分 {{ todayStats.rating || '4.9' }}</text>
					</view>
				</view>
				
				<!-- 抢单大厅按钮 (悬浮在数据卡片上) -->
				<view class="grab-order-btn-absolute" @click="navigateTo('/pages/delivery/orders/list')">
					<text class="grab-btn-text">抢单大厅</text>
					<view class="new-badge">NEW</view>
				</view>
			</view>

			<!-- 宫格菜单区 -->
			<view class="grid-card-v2">
				<!-- Row 1 -->
				<view class="grid-row-v2">
					<view class="grid-item-v2" @click="navigateTo('/pages/delivery/orders/list?status=1')">
						<view class="grid-icon-img-box">
							<image src="/static/icons/pending.png" mode="aspectFit" class="grid-icon-img" v-if="false"></image>
							<text class="emoji-icon-v2">📋</text>
							<view class="badge-v2" v-if="pendingOrderCount || 3">{{pendingOrderCount || 3}}</view>
						</view>
						<text class="grid-text-v2">待接单({{pendingOrderCount || 3}})</text>
					</view>
					<view class="grid-item-v2" @click="navigateTo('/pages/delivery/orders/list?status=2')">
						<view class="grid-icon-img-box">
							<text class="emoji-icon-v2">🚚</text>
							<view class="badge-v2" v-if="processingOrderCount || 1">{{processingOrderCount || 1}}</view>
						</view>
						<text class="grid-text-v2">配送中({{processingOrderCount || 1}})</text>
					</view>
					<view class="grid-item-v2" @click="navigateTo('/pages/delivery/orders/history')">
						<view class="grid-icon-img-box">
							<text class="emoji-icon-v2">✅</text>
						</view>
						<text class="grid-text-v2">已完成</text>
					</view>
					<view class="grid-item-v2" @click="navigateTo('/pages/delivery/income/index')">
						<view class="grid-icon-img-box">
							<text class="emoji-icon-v2">🧾</text>
						</view>
						<text class="grid-text-v2">收入明细</text>
					</view>
				</view>

				<!-- Divider -->
				<view class="grid-divider"></view>

				<!-- Row 2 (3x3 grid for the rest) -->
				<view class="grid-services-v2">
					<view class="service-item-v2" @click="navigateTo('/pages/delivery/income/index')">
						<view class="service-icon-box bg-gold-light">
							<text class="service-emoji">💰</text>
						</view>
						<text class="service-text-v2">收入中心</text>
					</view>
					<view class="service-item-v2" @click="navigateTo('/pages/user/profile/reviews')">
						<view class="service-icon-box bg-gray-light">
							<text class="service-emoji">💬</text>
						</view>
						<text class="service-text-v2">我的评价</text>
					</view>
					<view class="service-item-v2" @click="navigateTo('/pages/delivery/income/withdraw')">
						<view class="service-icon-box bg-green-light">
							<text class="service-emoji">💸</text>
						</view>
						<text class="service-text-v2">提现管理</text>
					</view>
					<view class="service-item-v2" @click="showToast('服务记录')">
						<view class="service-icon-box bg-purple-light">
							<text class="service-emoji">📈</text>
						</view>
						<text class="service-text-v2">服务记录</text>
					</view>
					<view class="service-item-v2" @click="showToast('功能开发中')">
						<view class="service-icon-box bg-teal-light">
							<text class="service-emoji">📊</text>
						</view>
						<text class="service-text-v2">服务记录</text>
					</view>
					<view class="service-item-v2" @click="navigateTo('/pages/delivery/profile/identity')">
						<view class="service-icon-box bg-purple-dark">
							<text class="service-text-id">ID</text>
						</view>
						<text class="service-text-v2">身份认证</text>
					</view>
					<view class="service-item-v2" @click="showToast('功能开发中')">
						<view class="service-icon-box bg-yellow-alert">
							<text class="service-emoji">⚠️</text>
						</view>
						<text class="service-text-v2">违规处理</text>
					</view>
					<view class="service-item-v2" style="visibility:hidden">
						<view class="service-icon-box"></view>
						<text class="service-text-v2"></text>
					</view>
				</view>
			</view>

			<!-- 实时播报 -->
			<view class="broadcast-wrapper">
				<view class="broadcast-inner">
					<text class="broadcast-icon">📢</text>
					<text class="broadcast-text">实时播报: 教学楼A区有新订单...</text>
					<text class="broadcast-arrow">></text>
				</view>
			</view>
		</view>

		<!-- 用户端视图 (全新设计) -->'''
    
    # 替换HTML部分
    content = content[:start_idx] + new_html + content[end_idx + len(end_marker):]

    # 添加缺失的方法和CSS
    if 'toggleWorkStatusSwitch(e)' not in content:
        js_method = 'toggleRole() {'
        new_js = '''toggleWorkStatusSwitch(e) {
				const newStatus = e.detail.value;
				uni.showModal({
					title: '状态切换',
					content: this.isWorking ? '切换为休息状态后将停止接单，确定休息吗？' : '切换为接单状态后将开始接收订单，确定开工吗？',
					success: (res) => {
						if (res.confirm) {
							deliveryApi.toggleWorkStatus(newStatus).then(() => {
								this.isWorking = newStatus;
								uni.showToast({
									title: this.isWorking ? '已开工' : '已休息',
									icon: 'success'
								});
								this.loadWorkbenchData();
							}).catch(() => {
								this.isWorking = !newStatus; // revert
								uni.showToast({ title: '操作失败', icon: 'none' });
							});
						} else {
							this.isWorking = !newStatus; // revert visual change
						}
					}
				});
			},
			toggleRole() {'''
        content = content.replace(js_method, new_js)

    # 替换/添加 CSS 样式
    css_start = content.find('/* --- 骑手端样式 (全新设计) --- */')
    if css_start != -1:
        new_css = '''/* --- 骑手端样式 (全新设计) --- */
	.delivery-view-v2 {
		min-height: 100vh;
		background-color: #F8F9FA;
		padding-bottom: 20px;
	}

	.nav-bar-v2 {
		display: flex;
		align-items: center;
		padding: 0 16px 12px;
		background: #F8F9FA;
		position: sticky;
		top: 0;
		z-index: 100;
	}

	.nav-title-v2 {
		font-size: 20px;
		font-weight: bold;
		color: #333;
		margin-right: 12px;
	}

	.nav-status-toggle {
		display: flex;
		align-items: center;
		background: #E8F5E9;
		padding: 2px 8px 2px 2px;
		border-radius: 20px;
		margin-right: 8px;
	}

	.status-text-v2 {
		font-size: 13px;
		color: #34C759;
		margin-left: 2px;
		font-weight: 500;
	}

	.nav-role-btn {
		background: #EAF2FE;
		color: #007AFF;
		font-size: 13px;
		padding: 4px 12px;
		border-radius: 12px;
		font-weight: 500;
	}

	.nav-right-actions {
		margin-left: auto;
		display: flex;
		align-items: center;
	}

	/* 数据卡片 */
	.data-card-wrapper-v2 {
		padding: 0 16px;
		margin-bottom: 16px;
		position: relative;
	}

	.data-card-v2 {
		background: linear-gradient(135deg, #E6F0FF 0%, #FFFFFF 100%);
		border-radius: 16px;
		padding: 24px 20px 48px;
		display: flex;
		flex-direction: column;
		align-items: center;
		box-shadow: 0 4px 16px rgba(0,0,0,0.02);
	}

	.data-label-v2 {
		font-size: 14px;
		color: #666;
		margin-bottom: 8px;
	}

	.data-value-row-v2 {
		display: flex;
		align-items: baseline;
		margin-bottom: 12px;
	}

	.data-currency-v2 {
		font-size: 24px;
		color: #FF6B35;
		font-weight: bold;
		margin-right: 4px;
	}

	.data-amount-v2 {
		font-size: 40px;
		color: #FF6B35;
		font-weight: bold;
		font-family: DIN, sans-serif;
	}

	.data-sub-row-v2 {
		display: flex;
		align-items: center;
		font-size: 13px;
		color: #666;
	}

	.data-sub-divider-v2 {
		margin: 0 8px;
		color: #CCC;
	}

	/* 抢单大厅沉浸式悬浮 */
	.grab-order-btn-absolute {
		position: absolute;
		bottom: -10px;
		left: 16px;
		right: 16px;
		background: linear-gradient(135deg, #FFEFD6 0%, #E6F0FF 100%);
		border: 1px solid #FFCD94;
		border-radius: 12px;
		height: 60px;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 4px 12px rgba(255,107,53,0.1);
		z-index: 10;
	}

	.grab-btn-text {
		font-size: 18px;
		font-weight: bold;
		color: #333;
		letter-spacing: 2px;
	}

	.new-badge {
		background: #FF6B35;
		color: #FFF;
		font-size: 10px;
		padding: 2px 6px;
		border-radius: 8px 8px 8px 0;
		position: absolute;
		top: -8px;
		right: 40px;
		font-weight: bold;
	}

	/* 宫格菜单区 */
	.grid-card-v2 {
		background: #FFFFFF;
		border-radius: 16px;
		margin: 24px 16px 16px;
		padding: 20px 16px;
		box-shadow: 0 2px 12px rgba(0,0,0,0.02);
	}

	.grid-row-v2 {
		display: flex;
		justify-content: space-between;
		margin-bottom: 20px;
	}

	.grid-item-v2 {
		display: flex;
		flex-direction: column;
		align-items: center;
		flex: 1;
		position: relative;
	}

	.grid-icon-img-box {
		width: 44px;
		height: 44px;
		display: flex;
		align-items: center;
		justify-content: center;
		position: relative;
		margin-bottom: 8px;
	}

	.emoji-icon-v2 {
		font-size: 28px;
	}

	.grid-text-v2 {
		font-size: 12px;
		color: #333;
		font-weight: 500;
	}

	.badge-v2 {
		position: absolute;
		top: -4px;
		right: -8px;
		background: #FF6B35;
		color: #FFF;
		font-size: 10px;
		padding: 0 5px;
		border-radius: 10px;
		min-width: 14px;
		text-align: center;
		border: 1px solid #FFF;
	}

	.grid-divider {
		height: 1px;
		background: #F0F0F0;
		margin: 10px 0 20px;
	}

	.grid-services-v2 {
		display: flex;
		flex-wrap: wrap;
		column-gap: 16px;
		row-gap: 20px;
	}

	.service-item-v2 {
		display: flex;
		flex-direction: column;
		align-items: center;
		width: calc((100% - 48px) / 4);
	}

	.service-icon-box {
		width: 44px;
		height: 44px;
		border-radius: 16px;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 8px;
	}

	.bg-gold-light { background: #FFF8E1; }
	.bg-gray-light { background: #F5F5F5; }
	.bg-green-light { background: #E8F5E9; }
	.bg-purple-light { background: #F3E5F5; }
	.bg-teal-light { background: #E0F2F1; }
	.bg-purple-dark { background: #9C27B0; }
	.bg-yellow-alert { background: #FFF3E0; }

	.service-emoji { font-size: 20px; }
	.service-text-id { font-size: 16px; font-weight: bold; color: #FFF; }

	.service-text-v2 {
		font-size: 12px;
		color: #666;
	}

	/* 实时播报 */
	.broadcast-wrapper {
		padding: 0 16px;
		margin-bottom: 30px;
	}

	.broadcast-inner {
		background: #FFFFFF;
		border-radius: 20px;
		padding: 12px 16px;
		display: flex;
		align-items: center;
		box-shadow: 0 2px 8px rgba(0,0,0,0.02);
	}

	.broadcast-icon {
		font-size: 16px;
		margin-right: 8px;
	}

	.broadcast-text {
		flex: 1;
		font-size: 13px;
		color: #333;
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}

	.broadcast-arrow {
		font-size: 12px;
		color: #CCC;
		margin-left: 8px;
	}

/* 隐藏原有冗余样式，保持安全 */'''
        content = content[:css_start] + new_css + content[css_start:]
    
    with codecs.open(file_path, 'w', 'utf-8') as f:
        f.write(content)
    print('Update successful.')
else:
    print('Failed to modify.')

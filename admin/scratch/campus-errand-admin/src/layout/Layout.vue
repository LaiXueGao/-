<template>
  <el-container class="layout-container">
    <el-aside width="240px" class="aside">
      <div class="logo">
        <h2>校园跑腿管理系统</h2>
      </div>
      <el-menu
        :default-active="$route.path"
        class="el-menu-vertical"
        background-color="#001529"
        text-color="#a6adb4"
        active-text-color="#fff"
        router>
        
        <el-submenu index="data">
          <template slot="title"><i class="el-icon-data-analysis"></i>数据统计与分析</template>
          <el-menu-item index="/data/dashboard">核心数据看板</el-menu-item>
          <el-menu-item index="/data/trend">趋势分析</el-menu-item>
          <el-menu-item index="/data/revenue">收益分析</el-menu-item>
        </el-submenu>

        <el-submenu index="user">
          <template slot="title"><i class="el-icon-user"></i>用户与配送员管理</template>
          <el-menu-item index="/user/audit">身份审核</el-menu-item>
          <el-menu-item index="/user/manage">用户管理</el-menu-item>
          <el-menu-item index="/user/blacklist">黑名单管理</el-menu-item>
          <el-menu-item index="/user/role">角色与权限管理</el-menu-item>
        </el-submenu>

        <el-submenu index="order">
          <template slot="title"><i class="el-icon-s-order"></i>订单与售后管理</template>
          <el-menu-item index="/order/monitor">订单监控</el-menu-item>
          <el-menu-item index="/order/after-sales">售后及投诉仲裁</el-menu-item>
          <el-menu-item index="/order/finance">财务对账</el-menu-item>
        </el-submenu>

        <el-submenu index="config">
          <template slot="title"><i class="el-icon-setting"></i>系统配置</template>
          <el-menu-item index="/config/notice">公告与通知</el-menu-item>
          <el-menu-item index="/config/fee">配置费用规则</el-menu-item>
          <el-menu-item index="/config/coupon">优惠卷发放</el-menu-item>
        </el-submenu>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <span class="breadcrumb">{{ $route.meta.title || '系统管理' }}</span>
        </div>
        <div class="header-right">
          <el-avatar size="small" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"></el-avatar>
          <span class="admin-name">管理员 Admin</span>
        </div>
      </el-header>
      
      <el-main class="main">
        <transition name="fade-transform" mode="out-in">
          <router-view></router-view>
        </transition>
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
export default {
  name: 'Layout'
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}
.aside {
  background-color: #001529;
  box-shadow: 2px 0 6px rgba(0,21,41,.35);
  z-index: 10;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  background-color: #002140;
  white-space: nowrap;
  overflow: hidden;
}
.logo h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}
.el-menu-vertical {
  border-right: none;
}
/* 选中项的渐变背景 */
.el-menu-item.is-active {
  background-color: #1890ff !important;
}

.header {
  background-color: #fff;
  height: 60px !important;
  box-shadow: 0 1px 4px rgba(0,21,41,.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 9;
}
.breadcrumb {
  font-size: 18px;
  font-weight: 500;
  color: #333;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
}
.admin-name {
  color: #666;
  font-size: 14px;
}
.main {
  background-color: #f0f2f5;
  padding: 24px;
  overflow-x: hidden;
}
</style>

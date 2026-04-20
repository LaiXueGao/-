import Vue from 'vue'
import Router from 'vue-router'
import Layout from '@/layout/Layout.vue'

Vue.use(Router)

export default new Router({
  mode: 'history',
  routes: [
    {
      path: '/',
      component: Layout,
      redirect: '/data/dashboard',
      children: [
        {
          path: 'data/dashboard',
          component: () => import('@/views/data/Dashboard.vue'),
          meta: { title: '核心数据看板' }
        },
        { path: 'user/audit', component: () => import('@/views/user/Audit.vue'), meta: { title: '身份审核' } },
        { path: 'user/manage', component: () => import('@/views/user/Manage.vue'), meta: { title: '用户管理' } },
        { path: 'user/blacklist', component: () => import('@/views/user/Blacklist.vue'), meta: { title: '黑名单管理' } },
        { path: 'user/role', component: () => import('@/views/user/Role.vue'), meta: { title: '角色与权限' } },

        { path: 'order/monitor', component: () => import('@/views/order/Monitor.vue'), meta: { title: '订单监控' } },
        { path: 'order/after-sales', component: () => import('@/views/order/AfterSales.vue'), meta: { title: '售后与投诉' } },
        { path: 'order/finance', component: () => import('@/views/order/Finance.vue'), meta: { title: '财务对账' } },

        { path: 'data/trend', component: () => import('@/views/data/Trend.vue'), meta: { title: '趋势分析' } },
        { path: 'data/revenue', component: () => import('@/views/data/Revenue.vue'), meta: { title: '收益分析' } },

        { path: 'config/notice', component: () => import('@/views/config/Notice.vue'), meta: { title: '公告与通知' } },
        { path: 'config/fee', component: () => import('@/views/config/Fee.vue'), meta: { title: '配置费用规则' } },
        { path: 'config/coupon', component: () => import('@/views/config/Coupon.vue'), meta: { title: '优惠卷发放' } },
      ]
    }
  ]
})

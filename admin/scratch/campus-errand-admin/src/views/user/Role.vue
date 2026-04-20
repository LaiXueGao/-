<template>
  <el-row :gutter="20">
    <el-col :span="8">
      <el-card class="beautiful-card" header="角色列表">
        <el-menu default-active="1" style="border-right: none">
          <el-menu-item index="1">超级管理员</el-menu-item>
          <el-menu-item index="2">客服人员</el-menu-item>
          <el-menu-item index="3">财务人员</el-menu-item>
        </el-menu>
        <el-button type="primary" size="small" style="margin-top:20px; width:100%;">新增角色</el-button>
      </el-card>
    </el-col>
    <el-col :span="16">
      <el-card class="beautiful-card" header="权限分配配置">
        <el-tree
          :data="permissions"
          show-checkbox
          node-key="id"
          :default-expanded-keys="[1, 2, 3, 4]"
          :default-checked-keys="[11, 12, 13]"
          :props="defaultProps">
        </el-tree>
        <div style="margin-top: 30px; text-align: right;">
          <el-button size="small">重置</el-button>
          <el-button type="primary" size="small" @click="save">保存权限</el-button>
        </div>
      </el-card>
    </el-col>
  </el-row>
</template>
<script>
export default {
  data() {
    return {
      permissions: [
        { id: 1, label: '系统监控', children: [{ id: 11, label: '数据看板查看' }, { id: 12, label: '收益分析查看' }] },
        { id: 2, label: '用户管理模块', children: [{ id: 21, label: '身份审核权限' }, { id: 22, label: '修改用户状态' }, { id: 23, label: '拉黑操作' }] },
        { id: 3, label: '售后与财务', children: [{ id: 31, label: '售后仲裁执行' }, { id: 32, label: '退款审核' }] },
        { id: 4, label: '系统设置', children: [{ id: 41, label: '公告推发' }, { id: 42, label: '规则调整' }] }
      ],
      defaultProps: { children: 'children', label: 'label' }
    }
  },
  methods: {
    save() {
      this.$message.success('保存角色权限配置成功！');
    }
  }
}
</script>

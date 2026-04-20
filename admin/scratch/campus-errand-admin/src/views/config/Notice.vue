<template>
  <el-row :gutter="20">
    <el-col :span="12">
      <el-card class="beautiful-card" header="新建广播/系统通知">
        <el-form label-width="100px">
          <el-form-item label="通知标题">
            <el-input placeholder="请输入通知主题"></el-input>
          </el-form-item>
          <el-form-item label="接收对象">
            <el-checkbox-group v-model="targets">
              <el-checkbox label="all">全体注册用户及骑手</el-checkbox>
              <el-checkbox label="users">仅普通用户</el-checkbox>
              <el-checkbox label="riders">仅通过审核的配送员</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          <el-form-item label="推送方式">
            <el-radio-group v-model="method">
              <el-radio label="app">APP站内信</el-radio>
              <el-radio label="wechat">微信服务号强推</el-radio>
              <el-radio label="sms">短信提示 (产生费用)</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="正文内容">
            <el-input type="textarea" :rows="6" placeholder="推送内容"></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="el-icon-s-promotion">立即下发通知</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </el-col>
    
    <el-col :span="12">
      <el-card class="beautiful-card" header="历史发布记录">
        <el-timeline>
          <el-timeline-item timestamp="2023-11-01 12:00" placement="top" type="primary">
            <el-card shadow="hover">
              <h4>关于期末考试周运力紧张的说明及基础跑腿费上调通知</h4>
              <p>管理员 Admin 提交推送</p>
            </el-card>
          </el-timeline-item>
          <el-timeline-item timestamp="2023-10-15 08:30" placement="top" type="success">
            <el-card shadow="hover">
              <h4>V2.0 更新：新增代买奶茶一键下单选项！</h4>
              <p>自动任务 (版本更新)</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </el-card>
    </el-col>
  </el-row>
</template>

<script>
export default {
  data() {
    return {
      targets: ['all'],
      method: 'app'
    }
  }
}
</script>

<template>
  <div class="panel">
    <div class="page-title">
      <h1>后台管理</h1>
    </div>
    <el-row :gutter="16">
      <el-col :span="8"><el-statistic title="商品管理" value="增改查 / 上下架" /></el-col>
      <el-col :span="8"><el-statistic title="用户管理" value="启用 / 禁用" /></el-col>
      <el-col :span="8"><el-statistic title="订单管理" value="查看支付状态" /></el-col>
    </el-row>
  </div>
</template>

# 修复 TooManyResultsException (Expected 1 but found 6) 实施计划

## 1. 问题分析
错误源于 MyBatis 的 `selectOne` 期望返回 1 条结果（或 null），但实际返回了 6 条。
这通常发生在 `getOne()` 调用时，对应的 Mapper 查询到了多条重复数据。

**怀疑点：**
- `FeeRule`: 某种 serviceType 存在 6 条激活状态的计费规则。
- `RunnerProfile`: 某个 userId 对应了 6 条骑手档案。

## 2. 修改步骤

### 2.1 优化 FeeRuleServiceImpl
在查询费用规则时，即使数据库存在冗余，也只取最新的一条。

- **文件**: `com.gk.erandrunning.service.impl.FeeRuleServiceImpl.java`
- **操作**: 在 `queryWrapper` 最后增加 `.last("LIMIT 1")`。

### 2.2 优化控制器中的 RunnerProfile 查询
- **文件**: `com.gk.erandrunning.controller.OrderController.java`
- **文件**: `com.gk.erandrunning.controller.DeliveryController.java`
- **操作**: 将所有的 `runnerProfileService.getOne(wrapper)` 修改为增加 `LIMIT 1` 的逻辑，防止因数据重复导致订单详情或个人中心打不开。

### 2.3 优化积分账户查询
- **文件**: `com.gk.erandrunning.service.impl.PointsAccountServiceImpl.java`
- **操作**: 同样增加 `LIMIT 1`。

## 3. 验证方案
1. 重新启动后端服务。
2. 访问前端“驿站代取”或“取件”页面（触发费用估算）。
3. 如果不再报错，说明代码层面已实现容错。

## 4. 彻底解决 (执行 SQL)
建议用户在数据库中运行以下查询排查并清理：
```sql
-- 查看是否有重复的激活规则
SELECT service_type, COUNT(*) FROM fee_rule WHERE is_active = 1 GROUP BY service_type HAVING COUNT(*) > 1;

-- 查看是否有重复的骑手档案
SELECT user_id, COUNT(*) FROM runner_profile GROUP BY user_id HAVING COUNT(*) > 1;
```

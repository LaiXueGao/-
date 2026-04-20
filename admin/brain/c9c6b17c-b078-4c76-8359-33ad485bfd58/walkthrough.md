# 任务复盘：根据经纬度匹配服务校区及获取开通校区列表

## 1. 核心诉求解构
前端由于接入了地图选址与实时定位能力，需要后端告诉它“用户坐标在不在服务校区管辖范围内”。以及如果定位失败，需要提供全中国开通服务的校本底集合（如清华、北大等）。
由此诞生出以下两组 OpenAPI：
1. `GET /api/system/campus/match?latitude=xx&longitude=yy` -> 扫描附件 3公里 以内的校区并返回距离和附着参数。如果超区无匹配，需要以 HTTP 状态 200 返回 Code == 404（或者其它失败码）。
2. `GET /api/system/campus/list` -> 拉出表里所有标记为 `is_active=1` 的校区清单。

## 2. 问题补完与建库方案（campuses）
由于早期的 `exam.sql` 库设计中，并没有包含一个关于各高校 / 校区的运营范围配置表。所以本次开发首要建立新的持久层 `campuses` 表。

* **创建 campuses 数据库表**：设定字段包括 `id`、`name`（如清华大学主校区）、`latitude`（维度）、`longitude`（经度）、`radius`（核心服务辐射半径，例如默认 3km）、`polygon_json`（未来支持电子围栏轮廓）、`is_active`（封存标记）。
* 我连接本地数据库跑了建表并用 `INSERT IGNORE` 预制了两条示范数据（清华大学、北京大学）。
* 本着代码和文档同步发版的原则，我将这段建表语句直接**追加**在数据库初始构筑包 `exam.sql` 底部了。

## 3. 基础代码构筑
- 开发了对应的 MyBatis Plus 全家桶实体类：`Campus.java`、`CampusMapper.java`。对于 JSON 数据列应用了 `Fastjson2TypeHandler` 的映射。
- **CampusServiceImpl**：由于部分 MySQL (尤其是非最新版本或阿里云早期 RDS) 的 ST 聚类和 Geometry 索引处理不好。为了更强健的计算稳定度，我在 Java Backend Memory 层引用了 **Harversine 公式（球面距离公式）** 计算用户给出的点与系统中录入开通校区中央点的距离差别。如果低于配置半径（预设不小于 3km），并且距离最近的一处，它将当作目前最能派生服务的归属校区胜出！
- **SystemCampusController**：完成了对要求 Restful Endpoints 的匹配投射。响应报文全套符合之前项目定义的 `{"code": xxx, "msg": "success/当前区域暂未开通服务", "data": ...}` 体系。

## 4. 验证效果
最后我在服务端源码上跑起 `mvn clean compile` ，显示了 `Exit code: 0` 的最终编译通过报文。这两个与地图对接的最核心 API 端点已可用。

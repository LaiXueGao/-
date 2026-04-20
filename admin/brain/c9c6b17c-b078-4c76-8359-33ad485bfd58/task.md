# 任务：根据经纬度匹配服务校区及获取开通校区列表 API 开发

- [x] **构思底层存储模型**：考虑到原版 `exam.sql` 并无存储所有校区边界与数据的 `campuses` 表。先草拟用于持久化校区数据的 DDL。
- [x] **应用数据库变更**：利用 MySQL 命令行工具向本地库添加 `campuses` 表，并植入示例校区（清华主校区、北大校区）以备跑通测试。修改 `exam.sql` 进行数据落地。
- [x] **建立持久化映射**：编写 `Campus.java` Entity 实体类及 `CampusMapper.java` 数据库访问层，使其兼容 MyBatis Plus 的数据读写标准。其中针对特殊 JSON 对象 (`polygon_json`) 给出了专属 `Fastjson2TypeHandler` 支撑序列化要求。
- [x] **核心服务开发**：实现 `CampusService.java` 及 `CampusServiceImpl.java`。采用计算地标点距离（*Harversine Formula*）的纯数学计算法代替难以强依赖引擎特定的空间索引搜索，匹配3公里以内的可送件校区。
- [x] **编写 Controller 层逻辑**：提供两枚 GET 端点：
    - `/api/system/campus/match` 以获取在服务范围周边的有效校区。
    - `/api/system/campus/list` 下发所有可直接手动选择接通服务的所有校区列表。
- [x] 验证代码可直接无误编译。

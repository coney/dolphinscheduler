# Apache DolphinScheduler - 代码智能体指南

## 项目概述

Apache DolphinScheduler是一个现代化的数据编排平台,支持敏捷、低代码开发高性能工作流。本项目致力于处理数据管道中的复杂任务依赖关系,并提供丰富的内置任务类型。

## 项目结构

### 核心模块

```
dolphinscheduler/
├── dolphinscheduler-alert/          # 告警模块
├── dolphinscheduler-api/            # API接口模块
├── dolphinscheduler-authentication/ # 认证模块
├── dolphinscheduler-common/         # 公共工具模块
├── dolphinscheduler-dao/            # 数据访问层
├── dolphinscheduler-datasource-plugin/ # 数据源插件
├── dolphinscheduler-dist/           # 分发打包模块
├── dolphinscheduler-e2e/            # 端到端测试
├── dolphinscheduler-extract/        # 提取模块
├── dolphinscheduler-master/         # Master服务器模块
├── dolphinscheduler-registry/       # 注册中心模块
├── dolphinscheduler-remote/         # 远程通信模块
├── dolphinscheduler-scheduler-plugin/ # 调度插件
├── dolphinscheduler-service/        # 业务服务层
├── dolphinscheduler-spi/            # SPI接口定义
├── dolphinscheduler-standalone-server/ # 独立服务器
├── dolphinscheduler-task-plugin/    # 任务插件
├── dolphinscheduler-ui/             # 前端UI模块
└── dolphinscheduler-worker/         # Worker服务器模块
```

## 技术栈

### 后端技术
- **语言**: Java 8+
- **框架**: Spring Boot, Spring Cloud
- **构建工具**: Maven
- **数据库**: MySQL, PostgreSQL
- **注册中心**: ZooKeeper
- **调度框架**: Quartz
- **RPC**: Netty

### 前端技术
- **框架**: Vue.js
- **UI组件**: Element UI
- **构建工具**: Node.js, npm/yarn

## 开发规范

### 代码规范
1. **Java代码规范**
   - 遵循Apache代码风格
   - 使用4个空格缩进
   - 类名使用大驼峰命名法
   - 方法名和变量名使用小驼峰命名法
   - 常量使用全大写加下划线

2. **前端代码规范**
   - 遵循Vue.js官方风格指南
   - 使用2个空格缩进
   - 组件名使用大驼峰命名法
   - 属性和方法名使用小驼峰命名法

### 提交规范
- 遵循[Commit Message规范](docs/docs/zh/contribute/join/commit-message.md)
- 格式: `[type] description`
- 类型包括: `feat`, `fix`, `docs`, `style`, `refactor`, `test`, `chore`

### 分支管理
- `dev`: 开发分支
- `master`: 主分支(稳定版本)
- `release-*`: 发布分支
- 功能分支: `feature/[feature-name]`
- 修复分支: `bugfix/[bug-name]`

## 常用开发任务

### 1. 构建项目
```bash
# 完整构建
mvn clean install

# 跳过测试构建
mvn clean install -DskipTests

# 构建特定模块
mvn clean install -pl dolphinscheduler-api -am
```

### 2. 运行测试
```bash
# 运行所有测试
mvn test

# 运行特定模块测试
mvn test -pl dolphinscheduler-api

# 运行单元测试
mvn test -Dtest=TestClassName
```

### 3. 代码格式化
```bash
# 使用pre-commit hooks
pre-commit run --all-files
```

### 4. 本地运行
```bash
# 独立模式运行
cd dolphinscheduler-standalone-server
mvn spring-boot:run
```

## 智能体工作指南

### 代码修改原则
1. **最小化修改**: 只修改必要的代码,避免过度重构
2. **保持兼容性**: 注意向后兼容,避免破坏现有API
3. **遵循现有模式**: 参考现有代码结构和设计模式
4. **添加必要注释**: 在复杂逻辑处添加中文注释
5. **处理异常情况**: 添加适当的异常处理和日志记录

### 新功能开发流程
1. 理解需求和现有架构
2. 在相应模块中创建或修改代码
3. 添加单元测试
4. 更新相关文档
5. 确保代码通过所有测试

### Bug修复流程
1. 定位问题根源
2. 编写复现测试用例
3. 修复问题
4. 验证修复效果
5. 确保不引入新问题

### 代码审查要点
- 代码是否符合项目规范
- 是否有潜在的性能问题
- 是否有安全漏洞
- 异常处理是否完善
- 日志记录是否合理
- 是否有足够的测试覆盖

## 模块开发指南

### API模块开发
- 位置: `dolphinscheduler-api/`
- RESTful API遵循Swagger规范
- 使用Spring MVC注解
- 统一返回格式使用`Result`类

### 任务插件开发
- 位置: `dolphinscheduler-task-plugin/`
- 实现`TaskChannel`接口
- 继承`AbstractTask`类
- 注册到SPI机制

### 数据源插件开发
- 位置: `dolphinscheduler-datasource-plugin/`
- 实现`DataSourceChannel`接口
- 继承`BaseDataSource`类

### 告警插件开发
- 位置: `dolphinscheduler-alert/dolphinscheduler-alert-plugins/`
- 实现`AlertChannel`接口
- 继承`AbstractAlert`类

## 测试指南

### 单元测试
- 使用JUnit 5
- 使用Mockito进行Mock
- 测试类命名: `*Test.java`
- 测试方法命名: `test*`或使用`@DisplayName`

### 集成测试
- 使用Spring Boot Test
- 使用`@SpringBootTest`注解
- 测试类命名: `*IT.java`

### E2E测试
- 位置: `dolphinscheduler-e2e/`
- 使用Playwright框架
- 测试关键用户流程

## 文档规范

### 中文文档
- 位置: `docs/docs/zh/`
- 使用Markdown格式
- 保持与英文文档同步

### API文档
- 使用Swagger注解
- 访问: `http://localhost:12345/dolphinscheduler/doc.html`

## 常见问题

### 1. 构建失败
- 检查Java版本(需要Java 8+)
- 检查Maven版本(需要Maven 3.6+)
- 清理本地仓库: `mvn clean`

### 2. 测试失败
- 检查数据库连接配置
- 检查测试数据准备
- 查看测试日志定位问题

### 3. 启动失败
- 检查端口占用
- 检查配置文件
- 查看启动日志

## 相关资源

- [官方文档](https://dolphinscheduler.apache.org/)
- [中文文档](docs/docs/zh/)
- [贡献指南](CONTRIBUTING.md)
- [开发环境搭建](docs/docs/zh/contribute/development-environment-setup.md)
- [架构设计](docs/docs/zh/architecture/design.md)
- [API标准](docs/docs/zh/contribute/api-standard.md)

## 联系方式

- 邮件列表: dev@dolphinscheduler.apache.org
- GitHub Issues: https://github.com/apache/dolphinscheduler/issues
- Twitter: @dolphinschedule

---

**注意**: 本文档由代码智能体维护,用于指导自动化开发任务。如有疑问,请参考官方文档或联系社区。

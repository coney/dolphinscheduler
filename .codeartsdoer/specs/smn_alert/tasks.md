# SMN 告警插件实现任务规划

## 任务概述

本任务规划基于需求规格文档（spec.md）和技术设计文档（design.md），将 SMN 告警插件的实现分解为可执行的具体任务。任务按照依赖关系和优先级进行组织，确保开发过程有序进行。

**总任务数**：8 个主任务，包含多个子任务
**预计工作量**：3-5 个工作日
**技术栈**：Java 8+、Maven、华为云 Java SDK、DolphinScheduler SPI

---

## 任务 1：项目基础结构搭建

**任务描述**：创建 SMN 告警插件的 Maven 项目基础结构，配置必要的依赖和构建插件。

**输入**：
- DolphinScheduler 告警插件目录结构规范
- 现有告警插件示例（如 DingTalk 插件）

**输出**：
- 完整的 Maven 项目结构
- 配置好的 pom.xml 文件
- SPI 服务配置文件

**验收标准**：
- Maven 项目可以成功编译
- 项目结构符合 DolphinScheduler 插件规范
- 所有必需依赖已正确配置

### 子任务 1.1：创建项目目录结构

**描述**：按照 DolphinScheduler 插件规范创建完整的目录结构。

**具体步骤**：
1. 在 `dolphinscheduler-alert/dolphinscheduler-alert-plugins/dolphinscheduler-alert-smn/` 下创建标准 Maven 目录结构
2. 创建 `src/main/java/org/apache/dolphinscheduler/plugin/alert/smn/` 源码目录
3. 创建 `src/main/resources/META-INF/services/` SPI 配置目录
4. 创建 `src/test/java/org/apache/dolphinscheduler/plugin/alert/smn/` 测试目录

### 子任务 1.2：配置 Maven pom.xml

**描述**：创建 pom.xml 文件，配置项目依赖和构建插件。

**具体步骤**：
1. 设置项目 GAV 坐标：groupId=org.apache.dolphinscheduler, artifactId=dolphinscheduler-alert-smn
2. 添加华为云 SDK 依赖（huaweicloud-sdk-smn、huaweicloud-sdk-core）
3. 添加 DolphinScheduler 依赖（dolphinscheduler-spi、dolphinscheduler-alert-api、dolphinscheduler-common）
4. 配置 maven-shade-plugin 用于打包
5. 设置依赖 scope 为 provided（避免依赖冲突）

### 子任务 1.3：创建 SPI 配置文件

**描述**：创建 Java SPI 服务配置文件，实现插件自动发现。

**具体步骤**：
1. 在 `src/main/resources/META-INF/services/` 目录下创建文件 `org.apache.dolphinscheduler.alert.api.AlertChannelFactory`
2. 文件内容为：`org.apache.dolphinscheduler.plugin.alert.smn.SmnAlertChannelFactory`

---

## 任务 2：实现参数常量定义类

**任务描述**：创建 SmnParamsConstants 类，定义所有配置参数的键名和显示名称常量。

**输入**：
- 需求规格中定义的配置参数列表
- 其他告警插件的参数常量示例

**输出**：
- SmnParamsConstants.java 文件

**验收标准**：
- 所有配置参数都有对应的常量定义
- 常量命名符合规范
- 代码风格符合 Apache 项目规范

### 子任务 2.1：定义参数键名常量

**描述**：定义所有配置参数的键名常量。

**具体步骤**：
1. 定义 SMN_ACCESS_KEY = "smn_access_key"
2. 定义 SMN_SECRET_KEY = "smn_secret_key"
3. 定义 SMN_REGION = "smn_region"
4. 定义 SMN_TOPIC_URN = "smn_topic_urn"
5. 定义 SMN_MESSAGE_FORMAT = "smn_message_format"

### 子任务 2.2：定义参数显示名称常量

**描述**：定义所有配置参数的显示名称常量。

**具体步骤**：
1. 定义 NAME_SMN_ACCESS_KEY = "Access Key"
2. 定义 NAME_SMN_SECRET_KEY = "Secret Key"
3. 定义 NAME_SMN_REGION = "Region"
4. 定义 NAME_SMN_TOPIC_URN = "Topic URN"
5. 定义 NAME_SMN_MESSAGE_FORMAT = "Message Format"

---

## 任务 3：实现告警通道工厂类

**任务描述**：创建 SmnAlertChannelFactory 类，实现 AlertChannelFactory 接口，提供插件注册和配置参数定义功能。

**输入**：
- AlertChannelFactory 接口定义
- 参数常量定义
- 其他插件工厂类示例

**输出**：
- SmnAlertChannelFactory.java 文件

**验收标准**：
- 正确实现 AlertChannelFactory 接口
- 返回正确的插件名称 "SMN"
- 提供完整的配置参数定义
- 使用 @AutoService 注解实现 SPI 自动注册

### 子任务 3.1：实现类基本结构

**描述**：创建类的基本结构，添加必要的注解和导入。

**具体步骤**：
1. 创建 SmnAlertChannelFactory 类
2. 添加 @AutoService(AlertChannelFactory.class) 注解
3. 实现 AlertChannelFactory 接口
4. 添加 Apache License 头注释

### 子任务 3.2：实现 name() 方法

**描述**：实现 name() 方法，返回插件名称。

**具体步骤**：
1. 实现 name() 方法
2. 返回字符串 "SMN"

### 子任务 3.3：实现 params() 方法

**描述**：实现 params() 方法，定义所有配置参数。

**具体步骤**：
1. 创建 Access Key 输入参数，设置为必填，添加长度验证（16-32字符）
2. 创建 Secret Key 输入参数，设置为必填，添加长度验证（32-64字符），设置为密码类型
3. 创建 Region 输入参数，设置为必填，设置默认值为 "cn-north-4"
4. 创建 Topic URN 输入参数，设置为必填，添加格式验证
5. 创建 Message Format 单选参数，选项为 text/json，默认值为 text
6. 将所有参数添加到 List 并返回

### 子任务 3.4：实现 create() 方法

**描述**：实现 create() 方法，创建 SmnAlertChannel 实例。

**具体步骤**：
1. 实现 create() 方法
2. 创建并返回新的 SmnAlertChannel 实例

---

## 任务 4：实现消息发送器类

**任务描述**：创建 SmnSender 类，封装华为云 SMN SDK 调用逻辑，实现消息发送和重试机制。

**输入**：
- 华为云 SMN SDK 文档
- 配置参数对象
- 重试策略设计

**输出**：
- SmnSender.java 文件

**验收标准**：
- 正确初始化华为云 SMN 客户端
- 实现消息发送功能
- 实现指数退避重试机制
- 正确处理各种异常场景
- 日志输出符合规范（不包含敏感信息）

### 子任务 4.1：实现类基本结构和构造函数

**描述**：创建类的基本结构，定义成员变量和构造函数。

**具体步骤**：
1. 创建 SmnSender 类
2. 定义成员变量：SmnClient client、SmnConfig config
3. 创建构造函数，接收配置参数并初始化客户端
4. 添加日志记录器（Logger）

### 子任务 4.2：实现 SMN 客户端初始化

**描述**：实现 initClient() 方法，初始化华为云 SMN 客户端。

**具体步骤**：
1. 创建 BasicCredentials 对象，使用 AK/SK 进行认证
2. 创建 SmnClient 配置对象，设置 Region 和认证信息
3. 初始化 SmnClient 实例
4. 添加异常处理，捕获认证失败等异常
5. 记录初始化日志（不包含 SK）

### 子任务 4.3：实现消息发送方法

**描述**：实现 send() 方法，发送消息到 SMN 服务。

**具体步骤**：
1. 创建 PublishRequest 对象
2. 设置 topicUrn、subject、message 等参数
3. 调用 SmnClient.publish() 方法发送消息
4. 解析 PublishResponse，获取 messageId
5. 构造成功的 AlertResult 并返回
6. 记录发送成功日志

### 子任务 4.4：实现异常处理和重试机制

**描述**：实现异常处理逻辑和指数退避重试机制。

**具体步骤**：
1. 捕获网络超时异常，实现指数退避重试（最多3次）
2. 捕获认证失败异常，返回 AUTH_FAILED 错误
3. 捕获 Topic 不存在异常，返回 TOPIC_NOT_FOUND 错误
4. 捕获限流异常，返回 RATE_LIMIT 错误
5. 捕获其他异常，返回通用错误信息
6. 记录错误日志（不包含敏感信息）

### 子任务 4.5：实现参数校验方法

**描述**：实现参数校验逻辑，确保配置参数完整有效。

**具体步骤**：
1. 校验 AK 不为空且长度符合要求
2. 校验 SK 不为空且长度符合要求
3. 校验 Region 格式正确（匹配 cn-xxx-n 模式）
4. 校验 Topic URN 格式正确（以 urn:smn: 开头）
5. 参数校验失败时抛出 IllegalArgumentException

---

## 任务 5：实现告警通道类

**任务描述**：创建 SmnAlertChannel 类，实现 AlertChannel 接口，处理告警请求并调用发送器发送消息。

**输入**：
- AlertChannel 接口定义
- AlertInfo 和 AlertResult 数据结构
- SmnSender 类

**输出**：
- SmnAlertChannel.java 文件

**验收标准**：
- 正确实现 AlertChannel 接口
- 正确解析 AlertInfo 中的配置参数
- 正确构造告警消息内容
- 正确调用 SmnSender 发送消息
- 正确处理异常并返回错误结果

### 子任务 5.1：实现类基本结构

**描述**：创建类的基本结构，实现 AlertChannel 接口。

**具体步骤**：
1. 创建 SmnAlertChannel 类
2. 实现 AlertChannel 接口
3. 添加日志记录器
4. 添加 Apache License 头注释

### 子任务 5.2：实现 process() 方法

**描述**：实现 process() 方法，处理告警发送请求。

**具体步骤**：
1. 从 AlertInfo 中获取 AlertData 和配置参数 Map
2. 调用 parseParams() 解析配置参数
3. 调用 buildMessage() 构造告警消息
4. 创建 SmnSender 实例
5. 调用 sender.send() 发送消息
6. 返回 AlertResult

### 子任务 5.3：实现参数解析方法

**描述**：实现 parseParams() 方法，从配置 Map 中解析参数。

**具体步骤**：
1. 从 Map 中获取 AK、SK、Region、Topic URN、Message Format 等参数
2. 校验必需参数不为空
3. 构造 SmnConfig 对象并返回
4. 参数缺失时返回 INVALID_CONFIG 错误

### 子任务 5.4：实现消息构造方法

**描述**：实现 buildMessage() 方法，构造 SMN 消息内容。

**具体步骤**：
1. 从 AlertData 中获取告警标题和内容
2. 根据消息格式（text/json）构造不同格式的消息
3. text 格式：直接使用告警内容
4. json 格式：构造 JSON 对象包含标题、内容、级别等信息
5. 返回消息字符串

---

## 任务 6：编写单元测试

**任务描述**：为所有核心类编写单元测试，确保代码质量和功能正确性。

**输入**：
- 已实现的各类代码
- JUnit 和 Mockito 测试框架

**输出**：
- SmnAlertChannelFactoryTest.java
- SmnSenderTest.java
- SmnAlertChannelTest.java

**验收标准**：
- 测试覆盖率达到 80% 以上
- 所有测试用例通过
- 测试代码符合规范

### 子任务 6.1：编写工厂类测试

**描述**：为 SmnAlertChannelFactory 编写单元测试。

**具体步骤**：
1. 测试 name() 方法返回 "SMN"
2. 测试 params() 方法返回完整的参数列表
3. 测试 create() 方法创建有效的 AlertChannel 实例
4. 验证参数定义的正确性（必填、验证规则等）

### 子任务 6.2：编写发送器测试

**描述**：为 SmnSender 编写单元测试。

**具体步骤**：
1. 使用 Mockito Mock SmnClient
2. 测试正常发送流程，验证返回成功结果
3. 测试参数校验逻辑，验证各种非法参数被正确拒绝
4. 测试网络超时重试机制
5. 测试各种异常场景（认证失败、Topic 不存在、限流等）
6. 验证日志输出不包含敏感信息

### 子任务 6.3：编写通道类测试

**描述**：为 SmnAlertChannel 编写单元测试。

**具体步骤**：
1. Mock SmnSender
2. 测试正常告警处理流程
3. 测试参数解析逻辑
4. 测试消息构造逻辑（text 和 json 格式）
5. 测试配置参数缺失时的错误处理

---

## 任务 7：集成测试和验证

**任务描述**：进行插件集成测试，验证插件在 DolphinScheduler 环境中的正确性。

**输入**：
- 已完成的插件代码
- DolphinScheduler 测试环境

**输出**：
- 集成测试报告
- 功能验证结果

**验收标准**：
- 插件可以正确加载到 DolphinScheduler
- 配置参数可以在管理界面正确显示
- 告警可以成功发送到华为云 SMN（使用测试 Topic）
- 异常场景可以正确处理

### 子任务 7.1：本地编译和打包

**描述**：在本地环境编译和打包插件。

**具体步骤**：
1. 执行 mvn clean install 编译项目
2. 检查编译结果，确保无错误
3. 检查生成的 JAR 文件
4. 验证 JAR 文件包含所有必需的类和资源

### 子任务 7.2：插件加载测试

**描述**：测试插件在 DolphinScheduler 中的加载。

**具体步骤**：
1. 将插件 JAR 复制到 DolphinScheduler 的 alert-plugins 目录
2. 启动 DolphinScheduler
3. 检查日志，确认插件被正确加载
4. 在管理界面查看告警类型列表，确认 "SMN" 类型出现

### 子任务 7.3：配置和发送测试

**描述**：测试告警配置和发送功能。

**具体步骤**：
1. 在管理界面创建 SMN 告警实例，配置测试参数
2. 触发测试告警
3. 检查告警发送日志
4. 在华为云 SMN 控制台查看消息是否成功发布
5. 测试各种异常场景（错误 AK/SK、错误 Topic URN 等）

---

## 任务 8：文档编写和代码审查

**任务描述**：编写插件使用文档，进行代码审查和优化。

**输入**：
- 已完成的插件代码
- 测试结果

**输出**：
- README.md 文档
- 代码审查报告
- 优化后的代码

**验收标准**：
- 文档清晰完整，用户可以按照文档使用插件
- 代码符合 Apache 项目规范
- 代码通过审查，无明显质量问题

### 子任务 8.1：编写 README 文档

**描述**：编写插件使用说明文档。

**具体步骤**：
1. 编写插件简介和功能说明
2. 编写环境要求（华为云账号、SMN 服务、AK/SK 等）
3. 编写安装部署步骤
4. 编写配置参数说明
5. 编写使用示例
6. 编写常见问题和解决方案

### 子任务 8.2：代码审查和优化

**描述**：进行代码审查，优化代码质量。

**具体步骤**：
1. 检查代码是否符合 Apache 编码规范
2. 检查是否有代码重复、冗余逻辑
3. 检查异常处理是否完善
4. 检查日志输出是否规范
5. 检查是否有安全风险（敏感信息泄露）
6. 根据审查结果进行代码优化

### 子任务 8.3：添加代码注释

**描述**：为关键类和方法添加详细的 JavaDoc 注释。

**具体步骤**：
1. 为每个类添加类级别的 JavaDoc，说明类的职责和用途
2. 为公共方法添加方法级别的 JavaDoc，说明参数、返回值、异常
3. 为复杂逻辑添加行内注释
4. 确保注释清晰、准确、有用

---

## 任务依赖关系

```plantuml
@startuml
Task1 --> Task2 : 依赖
Task1 --> Task3 : 依赖
Task2 --> Task3 : 依赖
Task3 --> Task5 : 依赖
Task4 --> Task5 : 依赖
Task1 --> Task4 : 依赖
Task5 --> Task6 : 依赖
Task6 --> Task7 : 依赖
Task7 --> Task8 : 依赖
@enduml
```

**任务执行顺序建议**：
1. 任务 1（项目基础结构）→ 任务 2（参数常量）→ 任务 3（工厂类）
2. 任务 1 → 任务 4（发送器类）
3. 任务 3 + 任务 4 → 任务 5（通道类）
4. 任务 5 → 任务 6（单元测试）
5. 任务 6 → 任务 7（集成测试）
6. 任务 7 → 任务 8（文档和审查）

---

## 风险和注意事项

1. **华为云 SDK 版本兼容性**：确保使用的华为云 SDK 版本与 DolphinScheduler 的依赖无冲突
2. **敏感信息安全**：SK 等敏感信息在日志、错误信息中必须脱敏
3. **网络超时处理**：华为云 SMN 服务可能因网络问题超时，需要实现健壮的重试机制
4. **并发安全**：SmnSender 在多线程环境下使用，需要确保线程安全
5. **资源释放**：SmnClient 等资源需要正确释放，避免资源泄露

---

## 验收检查清单

- [ ] 项目结构完整，符合 DolphinScheduler 插件规范
- [ ] 所有类已实现，功能完整
- [ ] 单元测试覆盖率 ≥ 80%，所有测试通过
- [ ] 集成测试通过，告警可以成功发送
- [ ] 代码符合 Apache 编码规范
- [ ] 文档完整清晰
- [ ] 无安全风险（敏感信息泄露）
- [ ] 异常处理完善，错误信息清晰
- [ ] 日志输出规范，便于问题排查

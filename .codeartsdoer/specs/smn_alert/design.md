# **1. 实现模型**

## **1.1 上下文视图**

SMN 告警插件作为 DolphinScheduler 告警体系的一个独立插件模块，通过实现标准的 AlertChannel 和 AlertChannelFactory 接口，无缝集成到 DolphinScheduler 的告警框架中。

```plantuml
@startuml
!define RECTANGLE class

package "DolphinScheduler 告警体系" {
    rectangle "Alert Plugin Manager" as manager
    interface "AlertChannel" as channel
    interface "AlertChannelFactory" as factory
}

package "SMN 告警插件" {
    rectangle "SmnAlertChannelFactory" as smn_factory
    rectangle "SmnAlertChannel" as smn_channel
    rectangle "SmnSender" as smn_sender
    rectangle "SmnParamsConstants" as smn_params
}

package "华为云 SDK" {
    rectangle "SmnClient" as smn_client
    rectangle "AuthCredentials" as auth
}

package "DolphinScheduler SPI" {
    rectangle "PluginParams" as params
}

manager --> factory : 加载插件
smn_factory ..|> factory : 实现
smn_channel ..|> channel : 实现
smn_factory --> smn_channel : 创建
smn_channel --> smn_sender : 委托发送
smn_sender --> smn_client : 调用 SDK
smn_sender --> auth : AK/SK 认证
smn_factory --> params : 定义配置参数
smn_factory --> smn_params : 使用常量

@enduml
```

## **1.2 服务/组件总体架构**

SMN 告警插件采用标准的 DolphinScheduler 告警插件架构，包含以下核心组件：

### **1.2.1 核心组件**

1. **SmnAlertChannelFactory**：告警通道工厂类
   - 职责：实现 AlertChannelFactory 接口，负责创建 SmnAlertChannel 实例并定义配置参数
   - 关键方法：
     - `name()`: 返回插件名称 "SMN"
     - `create()`: 创建 SmnAlertChannel 实例
     - `params()`: 返回配置参数定义列表

2. **SmnAlertChannel**：告警通道实现类
   - 职责：实现 AlertChannel 接口，处理告警发送请求
   - 关键方法：
     - `process(AlertInfo info)`: 处理告警并发送结果

3. **SmnSender**：消息发送器
   - 职责：封装华为云 SMN SDK 调用逻辑，负责实际的消息发送
   - 关键方法：
     - `send(String topicUrn, String subject, String message)`: 发送消息到 SMN
     - `initClient()`: 初始化 SMN 客户端

4. **SmnParamsConstants**：参数常量类
   - 职责：定义配置参数的键名和显示名称常量
   - 包含：AK、SK、Region、Topic URN 等参数的常量定义

### **1.2.2 组件交互流程**

```plantuml
@startuml
participant "Alert Plugin\nManager" as manager
participant "SmnAlertChannel\nFactory" as factory
participant "SmnAlertChannel" as channel
participant "SmnSender" as sender
participant "华为云 SMN\nClient" as smn

== 插件加载阶段 ==
manager -> factory : 扫描并加载插件
manager -> factory : 调用 params() 获取配置定义
factory --> manager : 返回参数定义列表

== 告警发送阶段 ==
manager -> factory : 调用 create() 创建通道
factory --> manager : 返回 SmnAlertChannel 实例
manager -> channel : 调用 process(AlertInfo)
channel -> channel : 解析告警参数
channel -> sender : 创建 SmnSender 实例
sender -> sender : initClient() 初始化客户端
sender -> smn : publish(topicUrn, message)
smn --> sender : 返回发布结果
sender --> channel : 返回发送结果
channel --> manager : 返回 AlertResult

@enduml
```

## **1.3 实现设计文档**

### **1.3.1 模块结构**

```
dolphinscheduler-alert-smn/
├── pom.xml                                    # Maven 项目配置文件
└── src/
    ├── main/
    │   ├── java/
    │   │   └── org/apache/dolphinscheduler/plugin/alert/smn/
    │   │       ├── SmnAlertChannel.java       # 告警通道实现
    │   │       ├── SmnAlertChannelFactory.java # 告警通道工厂
    │   │       ├── SmnSender.java             # 消息发送器
    │   │       └── SmnParamsConstants.java    # 参数常量定义
    │   └── resources/
    │       └── META-INF/
    │           └── services/
    │               └── org.apache.dolphinscheduler.alert.api.AlertChannelFactory
    │                                           # SPI 服务配置文件
    └── test/
        └── java/
            └── org/apache/dolphinscheduler/plugin/alert/smn/
                ├── SmnAlertChannelFactoryTest.java # 工厂类单元测试
                └── SmnSenderTest.java             # 发送器单元测试
```

### **1.3.2 技术选型**

| 技术组件 | 版本要求 | 用途说明 |
|---------|---------|---------|
| 华为云 Java SDK | 3.x 或更高 | 提供华为云 SMN 服务 API 调用能力 |
| DolphinScheduler SPI | 3.0.x | 提供插件接口和参数定义框架 |
| Google AutoService | 1.0+ | 自动生成 SPI 配置文件 |
| JUnit | 5.x | 单元测试框架 |
| Mockito | 4.x | Mock 测试框架 |

### **1.3.3 依赖管理**

**Maven 依赖配置：**

1. **华为云 SDK 依赖**：
   - `com.huaweicloud.sdk:huaweicloud-sdk-smn`: SMN 服务 SDK
   - `com.huaweicloud.sdk:huaweicloud-sdk-core`: 华为云核心 SDK

2. **DolphinScheduler 依赖**（provided scope）：
   - `dolphinscheduler-spi`: SPI 接口定义
   - `dolphinscheduler-alert-api`: 告警 API 接口
   - `dolphinscheduler-common`: 公共工具类

3. **测试依赖**：
   - `junit-jupiter`: JUnit 5 测试框架
   - `mockito-core`: Mockito Mock 框架

### **1.3.4 异常处理策略**

| 异常类型 | 处理策略 | 错误码 |
|---------|---------|--------|
| 配置参数缺失 | 直接返回错误，不发起请求 | INVALID_CONFIG |
| AK/SK 认证失败 | 记录日志，返回认证错误 | AUTH_FAILED |
| 网络连接超时 | 指数退避重试，最多 3 次 | NETWORK_TIMEOUT |
| Topic URN 不存在 | 返回错误，不重试 | TOPIC_NOT_FOUND |
| SMN 服务限流 | 返回限流错误 | RATE_LIMIT |
| Region 配置错误 | 返回区域错误 | INVALID_REGION |

### **1.3.5 日志规范**

1. **日志级别**：
   - INFO：记录告警发送的关键步骤（请求接收、发送成功、发送失败）
   - WARN：记录可恢复的异常（重试、降级）
   - ERROR：记录严重错误（认证失败、配置错误）
   - DEBUG：记录详细的调试信息（请求参数、响应内容）

2. **日志内容**：
   - 必须包含：告警 ID、Topic URN、操作类型、结果状态
   - 禁止包含：SK 等敏感信息

3. **日志格式**：
   ```
   [SMN-Alert] {操作类型} | AlertId: {告警ID} | Topic: {TopicUrn} | Status: {状态} | Message: {描述}
   ```

# **2. 接口设计**

## **2.1 总体设计**

SMN 告警插件需要实现 DolphinScheduler 告警体系的标准接口，同时提供华为云 SMN 服务的集成接口。

### **2.1.1 接口层次**

```plantuml
@startuml
interface "AlertChannelFactory" as factory {
    + name(): String
    + create(): AlertChannel
    + params(): List<PluginParams>
}

interface "AlertChannel" as channel {
    + process(AlertInfo): AlertResult
}

class "SmnAlertChannelFactory" as smn_factory {
    - params: List<PluginParams>
    + name(): String
    + create(): AlertChannel
    + params(): List<PluginParams>
}

class "SmnAlertChannel" as smn_channel {
    - sender: SmnSender
    + process(AlertInfo): AlertResult
    - parseParams(AlertInfo): SmnConfig
    - buildMessage(AlertData): String
}

class "SmnSender" as smn_sender {
    - client: SmnClient
    - config: SmnConfig
    + send(topicUrn, subject, message): AlertResult
    - initClient(): void
    - retrySend(request): PublishResponse
}

factory <|.. smn_factory
channel <|.. smn_channel
smn_factory --> smn_channel : creates
smn_channel --> smn_sender : uses

@enduml
```

## **2.2 接口清单**

### **2.2.1 SmnAlertChannelFactory 接口**

| 方法签名 | 返回类型 | 功能描述 |
|---------|---------|---------|
| `name()` | String | 返回插件名称 "SMN" |
| `create()` | AlertChannel | 创建 SmnAlertChannel 实例 |
| `params()` | List<PluginParams> | 返回配置参数定义列表 |

**params() 方法返回的参数列表：**

1. **Access Key (AK)**：
   - 类型：InputParam
   - 键名：`smn_access_key`
   - 显示名：Access Key
   - 必填：是
   - 验证：长度 16-32，仅字母数字

2. **Secret Key (SK)**：
   - 类型：InputParam
   - 键名：`smn_secret_key`
   - 显示名：Secret Key
   - 必填：是
   - 验证：长度 32-64
   - 特殊处理：前端显示为密码类型

3. **Region**：
   - 类型：InputParam
   - 键名：`smn_region`
   - 显示名：Region
   - 必填：是
   - 默认值：cn-north-4
   - 验证：格式 "cn-xxx-n"

4. **Topic URN**：
   - 类型：InputParam
   - 键名：`smn_topic_urn`
   - 显示名：Topic URN
   - 必填：是
   - 验证：格式 "urn:smn:..."

5. **消息格式**：
   - 类型：RadioParam
   - 键名：`smn_message_format`
   - 显示名：Message Format
   - 必填：否
   - 选项：text / json
   - 默认值：text

### **2.2.2 SmnAlertChannel 接口**

| 方法签名 | 返回类型 | 功能描述 |
|---------|---------|---------|
| `process(AlertInfo info)` | AlertResult | 处理告警并发送结果 |

**process() 方法处理流程：**

1. 从 AlertInfo 中提取配置参数
2. 校验参数完整性
3. 构造 SMN 消息内容
4. 调用 SmnSender 发送消息
5. 构造并返回 AlertResult

### **2.2.3 SmnSender 接口**

| 方法签名 | 返回类型 | 功能描述 |
|---------|---------|---------|
| `send(String topicUrn, String subject, String message)` | AlertResult | 发送消息到 SMN |
| `initClient()` | void | 初始化 SMN 客户端 |

**send() 方法处理流程：**

1. 检查客户端是否已初始化
2. 构造 PublishRequest
3. 调用 SMN SDK 发布消息
4. 处理响应或异常
5. 返回 AlertResult

### **2.2.4 内部数据结构**

**SmnConfig 配置对象：**

```java
class SmnConfig {
    String accessKey;      // 华为云 AK
    String secretKey;      // 华为云 SK
    String region;         // 区域标识
    String topicUrn;       // Topic URN
    String messageFormat;  // 消息格式
}
```

**AlertResult 返回结构：**

```java
class AlertResult {
    boolean success;       // 是否成功
    String message;        // 结果消息
    String errorCode;      // 错误码（失败时）
}
```

# **3. 数据模型**

## **3.1 设计目标**

SMN 告警插件的数据模型设计遵循以下原则：

1. **最小化存储**：插件本身不持久化数据，所有配置由 DolphinScheduler 告警体系管理
2. **类型安全**：使用强类型对象封装配置参数，避免运行时类型错误
3. **参数验证**：在数据模型层面提供参数验证能力
4. **敏感信息保护**：SK 等敏感信息在传输和日志中进行脱敏处理

## **3.2 模型实现**

### **3.2.1 配置参数模型**

**SmnParamsConstants 常量定义：**

| 常量名 | 值 | 用途 |
|-------|-----|-----|
| `SMN_ACCESS_KEY` | "smn_access_key" | AK 参数键名 |
| `NAME_SMN_ACCESS_KEY` | "Access Key" | AK 显示名称 |
| `SMN_SECRET_KEY` | "smn_secret_key" | SK 参数键名 |
| `NAME_SMN_SECRET_KEY` | "Secret Key" | SK 显示名称 |
| `SMN_REGION` | "smn_region" | Region 参数键名 |
| `NAME_SMN_REGION` | "Region" | Region 显示名称 |
| `SMN_TOPIC_URN` | "smn_topic_urn" | Topic URN 参数键名 |
| `NAME_SMN_TOPIC_URN` | "Topic URN" | Topic URN 显示名称 |
| `SMN_MESSAGE_FORMAT` | "smn_message_format" | 消息格式参数键名 |
| `NAME_SMN_MESSAGE_FORMAT` | "Message Format" | 消息格式显示名称 |

### **3.2.2 运行时数据模型**

**告警输入数据（AlertInfo）：**

由 DolphinScheduler 告警体系提供，包含：
- `AlertData`: 告警数据（标题、内容、级别等）
- `Map<String, String> params`: 配置参数键值对

**告警输出数据（AlertResult）：**

由插件构造返回，包含：
- `success`: 布尔值，标识是否成功
- `message`: 字符串，结果描述或错误信息
- `errorCode`: 字符串，错误码（可选）

### **3.2.3 华为云 SDK 数据模型**

**PublishRequest 请求结构：**

- `topicUrn`: String，Topic 的 URN
- `subject`: String，消息主题（可选）
- `message`: String，消息内容
- `messageStructure`: String，消息结构（可选）

**PublishResponse 响应结构：**

- `messageId`: String，发布的消息 ID
- `requestId`: String，请求 ID

### **3.2.4 数据流转图**

```plantuml
@startuml
rectangle "DolphinScheduler\n告警体系" as ds {
    object "AlertInfo" as alert_info {
        AlertData data
        Map<String, String> params
    }
}

rectangle "SMN 告警插件" as plugin {
    object "SmnConfig" as config {
        String accessKey
        String secretKey
        String region
        String topicUrn
        String messageFormat
    }
    
    object "AlertResult" as result {
        boolean success
        String message
        String errorCode
    }
}

rectangle "华为云 SMN SDK" as sdk {
    object "PublishRequest" as request {
        String topicUrn
        String subject
        String message
    }
    
    object "PublishResponse" as response {
        String messageId
        String requestId
    }
}

alert_info --> config : 解析参数
config --> request : 构造请求
response --> result : 构造结果

@enduml
```

# **4. 部署与配置**

## **4.1 插件打包**

SMN 告警插件作为独立的 Maven 模块，打包为 JAR 文件：

1. **打包方式**：使用 maven-shade-plugin 打包为独立 JAR
2. **输出路径**：`target/dolphinscheduler-alert-smn-{version}.jar`
3. **部署位置**：DolphinScheduler 的 `alert-plugins/` 目录

## **4.2 配置管理**

配置参数通过 DolphinScheduler 管理界面进行配置，存储在 DolphinScheduler 的数据库中：

1. **配置入口**：告警实例管理页面
2. **配置存储**：由 DolphinScheduler 告警体系统一管理
3. **配置加密**：SK 等敏感字段由 DolphinScheduler 进行加密存储

## **4.3 插件加载**

通过 Java SPI 机制自动加载：

1. **SPI 配置文件**：`META-INF/services/org.apache.dolphinscheduler.alert.api.AlertChannelFactory`
2. **自动发现**：DolphinScheduler 启动时自动扫描并加载插件
3. **插件注册**：通过 `@AutoService` 注解自动生成 SPI 配置

# **5. 测试策略**

## **5.1 单元测试**

1. **SmnAlertChannelFactoryTest**：
   - 测试 `name()` 返回正确名称
   - 测试 `params()` 返回完整参数定义
   - 测试 `create()` 创建有效实例

2. **SmnSenderTest**：
   - 测试正常发送流程
   - 测试参数校验逻辑
   - 测试异常处理和重试机制
   - 测试各种错误场景

## **5.2 集成测试**

1. **配置加载测试**：测试插件能否正确加载配置参数
2. **告警发送测试**：测试完整的告警发送流程（需要 Mock SMN 服务）
3. **异常场景测试**：测试各种异常情况的处理

## **5.3 Mock 策略**

使用 Mockito 框架 Mock 以下组件：
- 华为云 SMN Client：避免真实调用
- 网络请求：模拟超时、失败等场景
- DolphinScheduler 告警体系：隔离测试插件逻辑

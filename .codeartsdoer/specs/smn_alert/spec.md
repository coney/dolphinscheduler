# **1. 组件定位**

## **1.1 核心职责**

本组件负责通过华为云 SMN 服务发送告警通知，实现将 DolphinScheduler 的告警信息推送到华为云 SMN 消息通知服务。

## **1.2 核心输入**

1. **告警触发请求**：来自 DolphinScheduler 告警体系的告警事件，包含告警标题、告警内容、告警级别等信息
2. **用户配置参数**：用户在 DolphinScheduler 管理界面配置的 SMN 告警参数，包括华为云 AK/SK、区域、Topic URN 等
3. **插件加载信号**：DolphinScheduler 系统启动时的插件扫描和加载信号

## **1.3 核心输出**

1. **告警发送结果**：返回给 DolphinScheduler 告警体系的处理结果，标识告警是否成功发送
2. **SMN 消息发布**：发送到华为云 SMN 服务的消息，包含告警标题和内容
3. **错误信息**：当告警发送失败时，返回详细的错误信息供用户排查问题

## **1.4 职责边界**

本组件不负责以下事项：

1. **不负责告警规则的创建和管理**：告警规则的配置由 DolphinScheduler 核心告警模块负责
2. **不负责告警内容的生成**：告警内容由 DolphinScheduler 告警体系生成，本组件只负责发送
3. **不负责华为云资源的创建和管理**：华为云 SMN Topic、AK/SK 等资源需要用户在华为云控制台提前创建
4. **不负责消息的最终投递**：消息投递给订阅者由华为云 SMN 服务负责

# **2. 领域术语**

**SMN (Simple Message Notification)**
: 华为云提供的消息通知服务，支持多种消息推送方式，包括短信、邮件、HTTP 推送等。

**AK/SK (Access Key/Secret Key)**
: 华为云的访问密钥对，用于对华为云 API 请求进行签名认证。AK 是访问密钥 ID，SK 是秘密访问密钥。

**Topic URN**
: 华为云 SMN 主题的唯一资源标识符，用于标识具体的消息主题。

**Region**
: 华为云的地域标识，用于指定 SMN 服务所在的地理区域，如 cn-north-4、cn-south-1 等。

**AlertChannel**
: DolphinScheduler 告警通道接口，所有告警插件必须实现该接口以接入告警体系。

**AlertChannelFactory**
: DolphinScheduler 告警通道工厂接口，用于创建告警通道实例并提供配置参数定义。

# **3. 角色与边界**

## **3.1 核心角色**

1. **DolphinScheduler 管理员**：负责在 DolphinScheduler 管理界面配置 SMN 告警参数，包括 AK/SK、Region、Topic URN 等信息
2. **DolphinScheduler 用户**：接收通过 SMN 服务推送的告警通知

## **3.2 外部系统**

1. **DolphinScheduler 告警体系**：调用本插件发送告警，提供告警数据和配置参数
2. **华为云 SMN 服务**：接收本插件发送的消息发布请求，并将消息推送给订阅者
3. **华为云 IAM 服务**：验证 AK/SK 的有效性，为 API 请求提供认证支持

## **3.3 交互上下文**

```plantuml
@startuml
!define RECTANGLE class

rectangle "SMN 告警插件" as plugin {
}

actor "DolphinScheduler\n管理员" as admin
actor "DolphinScheduler\n用户" as user

rectangle "DolphinScheduler\n告警体系" as alert_system
rectangle "华为云 SMN\n服务" as smn
rectangle "华为云 IAM\n服务" as iam

admin --> plugin : 配置 AK/SK、Region、Topic URN
alert_system --> plugin : 触发告警请求
plugin --> smn : 发布消息
plugin --> iam : AK/SK 认证
smn --> user : 推送告警通知

@enduml
```

# **4. DFX约束**

## **4.1 性能**

1. **告警发送响应时间**：单条告警发送请求的处理时间应不超过 5 秒（包含网络通信时间）
2. **并发处理能力**：插件应支持至少 10 个并发告警发送请求
3. **资源占用**：插件运行时的内存占用应不超过 100MB

## **4.2 可靠性**

1. **网络超时重试**：当网络请求超时时，应进行至少 3 次重试，每次重试间隔应采用指数退避策略
2. **错误信息完整性**：当告警发送失败时，应返回包含错误码、错误描述、请求 ID 的完整错误信息
3. **配置参数验证**：在插件初始化时应对配置参数进行完整性验证，避免运行时错误

## **4.3 安全性**

1. **AK/SK 加密存储**：AK/SK 等敏感信息在数据库中应加密存储，不得明文存储
2. **传输加密**：与华为云 SMN 服务的通信应使用 HTTPS 协议，确保传输安全
3. **日志脱敏**：日志输出中不得包含 SK 等敏感信息

## **4.4 可维护性**

1. **日志记录**：应记录告警发送的关键步骤，包括请求接收、参数解析、API 调用、结果返回等
2. **监控指标**：应提供告警发送成功率、平均响应时间等监控指标
3. **错误分类**：应对错误进行分类，包括配置错误、网络错误、认证错误、服务错误等

## **4.5 兼容性**

1. **DolphinScheduler 版本兼容**：插件应兼容 DolphinScheduler 3.0.x 及以上版本
2. **华为云 SDK 版本**：应使用华为云官方 Java SDK 的稳定版本
3. **Java 版本**：应支持 Java 8 及以上版本

# **5. 核心能力**

## **5.1 SMN 告警发送**

### **5.1.1 业务规则**

1. **参数完整性校验**：在发送告警前，必须校验所有必需参数的完整性和有效性

   a. 验收条件：[缺少必需参数时] → [返回参数校验失败错误，不发起 SMN 请求]

2. **AK/SK 认证**：必须使用配置的 AK/SK 对华为云 API 请求进行签名认证

   a. 验收条件：[AK/SK 无效时] → [返回认证失败错误，错误信息包含认证失败原因]

3. **消息内容构造**：必须将 DolphinScheduler 告警数据转换为 SMN 消息格式

   a. 验收条件：[接收到告警请求时] → [构造包含告警标题和内容的 SMN 消息]

4. **Topic URN 验证**：发送消息前应验证 Topic URN 的格式有效性

   a. 验收条件：[Topic URN 格式错误时] → [返回参数格式错误提示]

5. **区域设置**：必须根据配置的 Region 连接到对应区域的 SMN 服务

   a. 验收条件：[配置 Region 为 cn-north-4 时] → [连接到华北四区的 SMN 服务]

6. **禁止项**：禁止在日志或错误信息中输出 SK 等敏感信息

   a. 验收条件：[发生错误时] → [错误信息中不包含 SK 明文]

### **5.1.2 交互流程**

```plantuml
@startuml
actor "DolphinScheduler\n告警体系" as alert_system
participant "SMN 告警插件" as plugin
participant "华为云 SMN SDK" as sdk
participant "华为云 SMN 服务" as smn

alert_system -> plugin : 发送告警请求(AlertInfo)
activate plugin

plugin -> plugin : 解析告警参数
plugin -> plugin : 校验配置参数

alt 参数校验失败
    plugin --> alert_system : 返回错误(参数不完整)
else 参数校验成功
    plugin -> plugin : 构造 SMN 消息
    plugin -> sdk : 初始化 SMN 客户端(AK/SK, Region)
    sdk -> smn : 发布消息(Topic URN, Message)
    
    alt 发布成功
        smn --> sdk : 返回消息 ID
        sdk --> plugin : 返回成功结果
        plugin --> alert_system : 返回成功(消息 ID)
    else 发布失败
        smn --> sdk : 返回错误信息
        sdk --> plugin : 返回失败结果
        plugin --> alert_system : 返回失败(错误信息)
    end
end

deactivate plugin
@enduml
```

### **5.1.3 异常场景**

1. **配置参数缺失**

   a. 触发条件：[AK、SK、Region 或 Topic URN 任一参数为空或未配置]

   b. 系统行为：[不发起网络请求，直接返回参数校验失败错误]

   c. 用户感知：[错误码：INVALID_CONFIG，提示：SMN 告警配置参数不完整，请检查配置]

2. **AK/SK 认证失败**

   a. 触发条件：[提供的 AK/SK 无效或已失效]

   b. 系统行为：[记录认证失败日志，返回认证错误]

   c. 用户感知：[错误码：AUTH_FAILED，提示：华为云认证失败，请检查 AK/SK 是否正确]

3. **网络连接超时**

   a. 触发条件：[与华为云 SMN 服务的网络连接超时]

   b. 系统行为：[按照指数退避策略进行重试，最多重试 3 次]

   c. 用户感知：[错误码：NETWORK_TIMEOUT，提示：网络连接超时，请检查网络连通性]

4. **Topic URN 不存在**

   a. 触发条件：[配置的 Topic URN 在华为云 SMN 服务中不存在]

   b. 系统行为：[返回 Topic 不存在错误，不进行重试]

   c. 用户感知：[错误码：TOPIC_NOT_FOUND，提示：Topic URN 不存在，请检查配置]

5. **SMN 服务限流**

   a. 触发条件：[请求频率超过华为云 SMN 服务的限流阈值]

   b. 系统行为：[返回限流错误，建议用户调整告警频率]

   c. 用户感知：[错误码：RATE_LIMIT，提示：请求频率超限，请稍后重试]

6. **Region 配置错误**

   a. 触发条件：[配置的 Region 不存在或格式错误]

   b. 系统行为：[返回区域配置错误]

   c. 用户感知：[错误码：INVALID_REGION，提示：区域配置错误，请检查 Region 参数]

## **5.2 插件配置管理**

### **5.2.1 业务规则**

1. **配置参数定义**：必须提供完整的配置参数定义，供 DolphinScheduler 管理界面展示

   a. 验收条件：[插件加载时] → [返回包含 AK、SK、Region、Topic URN 的参数定义列表]

2. **参数必填标识**：必需参数必须标记为必填，供前端进行校验

   a. 验收条件：[AK、SK、Region、Topic URN 参数] → [标记为必填项]

3. **参数输入提示**：应为每个配置参数提供输入提示和说明

   a. 验收条件：[用户查看配置界面时] → [显示每个参数的输入提示和说明]

4. **插件名称**：插件必须提供唯一的名称标识，用于在告警类型列表中展示

   a. 验收条件：[插件注册时] → [返回插件名称 "SMN"]

### **5.2.2 交互流程**

```plantuml
@startuml
actor "DolphinScheduler\n管理员" as admin
participant "DolphinScheduler\n管理界面" as ui
participant "SMN 告警插件" as plugin

admin -> ui : 打开告警配置页面
ui -> plugin : 请求插件参数定义
plugin --> ui : 返回参数定义列表
ui --> admin : 展示配置表单

admin -> ui : 填写配置参数
ui -> ui : 前端参数校验
ui -> plugin : 保存配置参数
plugin --> ui : 返回保存结果
ui --> admin : 显示配置成功

@enduml
```

### **5.2.3 异常场景**

1. **参数格式错误**

   a. 触发条件：[用户输入的参数格式不符合要求，如 Region 格式错误]

   b. 系统行为：[前端进行格式校验，阻止提交]

   c. 用户感知：[界面提示：参数格式错误，请检查输入]

2. **配置保存失败**

   a. 触发条件：[数据库保存配置参数失败]

   b. 系统行为：[记录错误日志，返回保存失败]

   c. 用户感知：[错误提示：配置保存失败，请稍后重试]

# **6. 数据约束**

## **6.1 SMN 告警配置参数**

1. **Access Key (AK)**：华为云访问密钥 ID，必填，长度为 16-32 个字符，仅包含字母和数字
2. **Secret Key (SK)**：华为云秘密访问密钥，必填，长度为 32-64 个字符，加密存储
3. **Region**：华为云地域标识，必填，格式为 "cn-xxx-n"，如 cn-north-4、cn-south-1 等
4. **Topic URN**：SMN 主题的资源标识符，必填，格式为 "urn:smn:region:account-id:topic-name"
5. **消息格式**：消息发送格式，可选，支持 text 和 json 两种格式，默认为 text

## **6.2 告警数据**

1. **告警标题**：告警消息的标题，必填，最大长度 256 个字符
2. **告警内容**：告警消息的详细内容，必填，最大长度 4096 个字符
3. **告警级别**：告警的严重程度，可选，支持 INFO、WARN、ERROR、FATAL 四个级别

## **6.3 告警结果**

1. **状态**：告警发送的状态标识，必填，取值为 success 或 failed
2. **消息**：结果描述信息，必填，成功时包含消息 ID，失败时包含错误描述
3. **错误码**：失败时的错误代码，可选，用于问题定位和分类

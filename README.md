# 智能汽车租赁平台 SmartRentCar

基于 `Spring Boot 3 + Vue3` 的智能汽车租赁平台，覆盖用户端、商家端、管理员端，并提供 Redis 库存同步与 AI 智能推荐演示。

## 技术栈

- 后端：Spring Boot 3.3、Spring Security、JWT、MyBatis-Plus、Redis、MySQL/H2
- 前端：Vue3、Vite、TypeScript、Pinia、Vue Router、Element Plus
- AI：OpenAI 兼容接口；未配置密钥时启用本地规则推荐

## 默认账号

- 用户：`user / demo123456`
- 商家：`merchant / demo123456`
- 管理员：`admin / admin123456`

## 本地快速启动

后端默认使用 H2 内存数据库，方便没有 MySQL 的电脑直接演示。

```powershell
cd backend
$env:SERVER_PORT="8081"
mvn spring-boot:run
```

前端：

```powershell
cd frontend
npm install
npm run dev
```

浏览器打开 `http://localhost:5173`。前端开发服务器默认把 `/api` 代理到 `http://localhost:8081`，如需修改可设置 `VITE_API_TARGET`。

## Redis

默认连接 `127.0.0.1:6379`。如果 Redis 未启动，车辆库存仍会回退到数据库逻辑，演示主流程不受影响；启动 Redis 后可体现缓存同步能力。

```powershell
redis-server
```

## MySQL 模式

1. 安装并启动 MySQL。
2. 执行 [docs/init-mysql.sql](docs/init-mysql.sql)。
3. 使用 MySQL profile 启动后端：

```powershell
$env:SPRING_PROFILES_ACTIVE="mysql"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="你的密码"
cd backend
mvn spring-boot:run
```

开发演示数据由后端启动时自动写入。

## AI 配置

未配置时使用本地规则推荐；配置后使用 OpenAI 兼容聊天补全接口生成推荐总结与问答。

```powershell
$env:AI_BASE_URL="https://api.openai.com/v1"
$env:AI_API_KEY="你的Key"
$env:AI_MODEL="gpt-4o-mini"
```

## 演示闭环

1. 使用用户账号登录。
2. 首页输入预算、人数、场景，点击 AI 推荐。
3. 进入车辆详情，下单并模拟支付。
4. 使用商家账号进入商家工作台，确认订单、标记取车、完成订单。
5. 回到用户账号，在订单中心提交评价。
6. 管理员账号可查看平台统计、用户、商家、车辆与订单。

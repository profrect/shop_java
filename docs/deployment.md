# 部署文档

## 运行组件

- 后端：Java 21 + Spring Boot 3.5.14。
- 前台：Vue 3 + Vite。
- 后台：Vue 3 + Vite。
- 数据库：MySQL 8.4。
- 缓存和限流：Redis。

## 环境变量和配置

后端配置入口：`backend/src/main/resources/application.yml`。

核心配置项：

- MySQL 连接地址、账号、密码。
- Redis 地址和端口。
- JWT 密钥和过期时间。
- 前台、后台跨域来源。

资金相关规则：

- 充值、提现、转账、奖励必须通过钱包服务。
- 钱包余额变动必须写账变流水。
- 运营假数据只用于展示，不进入账务统计。
- 支付通道和归集订单当前只保存配置和审计状态，不接真实链上服务。

## 本地启动

1. 启动 MySQL 和 Redis。

```bash
cd /Users/aa/data/java/deploy && docker compose up -d
```

当前本机存在 Docker Compose 插件问题时，上述命令可能失败，需要先修复本机 Docker Compose 环境，或手动提供 MySQL 和 Redis。

2. 启动后端。

```bash
cd /Users/aa/data/java/backend && mvn spring-boot:run
```

3. 启动前台。

```bash
cd /Users/aa/data/java/web && npm install && npm run dev
```

4. 启动后台。

```bash
cd /Users/aa/data/java/admin && npm install && npm run dev
```

## 构建和验证

当前可执行验证：

```bash
cd /Users/aa/data/java/backend && mvn -DskipTests compile
cd /Users/aa/data/java/web && npm exec vue-tsc -b
cd /Users/aa/data/java/admin && npm exec vue-tsc -b
```

本机 Node 为 `v16.20.2` 时，完整 Vite build 会被 Node 版本阻塞。生产构建建议使用 Node `20.19+` 或 `22.12+`。

## 生产部署建议

- 后端通过 systemd、Docker 或其他进程管理器守护。
- 前台和后台先构建静态文件，再由 Nginx 提供访问。
- Nginx 将 `/api` 代理到后端。
- MySQL 开启定时备份。
- Redis 开启持久化或明确接受缓存丢失。
- JWT 密钥必须使用生产随机密钥，不复用开发配置。
- 默认管理员首次登录后必须修改密码。

## 上线前检查

- Flyway 迁移已完整执行。
- 后台管理员账号存在且角色为 `ADMIN`。
- `SUPER_ADMIN` 角色拥有完整权限。
- 支付通道仅配置公开地址和业务参数，不保存外部私钥。
- 风控限流规则已开启。
- 上传策略已配置后缀、MIME 和大小限制。
- 报表导出接口可正常下载 CSV。
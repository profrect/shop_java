# 任务商城项目

## 项目结构

- `backend`：Java 21 + Spring Boot 3.5.14 后端服务
- `web`：Vue 3 + TypeScript 前台 H5
- `admin`：Vue 3 + TypeScript 后台管理端
- `deploy`：本地 MySQL、Redis 编排
- `docs`：部署、管理员手册和运维检查清单
- `scripts`：本地开发脚本

## 本地端口

- 后端 API：`http://localhost:8080/api`
- 前台 H5：`http://localhost:5173`
- 后台管理端：`http://localhost:5174/admin/`
- MySQL：`localhost:3306`
- Redis：`localhost:6379`

## 启动顺序

1. 启动 MySQL 和 Redis：

```bash
cd deploy && docker compose up -d
```

2. 启动后端：

```bash
./scripts/dev-backend.sh
```

3. 启动前台：

```bash
./scripts/dev-web.sh
```

4. 启动后台：

```bash
./scripts/dev-admin.sh
```

## 当前状态

已完成任务商城/会员收益平台完整复刻范围的主要模块：

- 账号、注册登录、JWT、管理员边界和 RBAC。
- 会员资料、实名审核、账号安全、登录日志、找回密码、资金密码、Google Auth/Telegram 数据边界。
- 钱包、充值、提现、冻结/解冻、账变流水、VIP 购买、任务收益和邀请返佣。
- 普通任务、签到、分享任务、抽奖、排行榜、运营假数据、任务中心、商品化任务和任务计划。
- 站内消息、公告弹窗、后台订单提醒、多语言资源和内容配置。
- 支付通道、站内转账、支付订单、归集订单和 USDT 自动化适配边界。
- 风控 IP 黑白名单、限流、敏感操作规则、Cloudflare 本地规则框架和上传安全策略。
- 综合报表、团队报表、返佣明细、财务日报、代理列表、充值返利排行、综合统计和 CSV 导出。

资金边界：所有真实余额变动都通过钱包服务、钱包行锁、业务类型 + 业务单号幂等和账变流水完成。运营假数据、内容、多语言、通知、支付适配框架和报表不直接修改钱包余额。

## 文档

- 部署文档：`docs/deployment.md`
- 管理员手册：`docs/admin-manual.md`
- 运维检查清单：`docs/operations-checklist.md`
- 阶段检查点：`docs/phase-1-checkpoints.md`

## 验证

常用验证命令：

```bash
cd backend && mvn -DskipTests compile
cd web && npm exec vue-tsc -b
cd admin && npm exec vue-tsc -b
```

当前本机 Node 为 `v16.20.2` 时，完整 Vite build 会被 Node 版本阻塞。生产构建建议使用 Node `20.19+` 或 `22.12+`。

本机 Docker Compose 插件不可用时，`deploy/docker-compose.yml` 需要在可用 Docker Compose 环境执行，或手动提供 MySQL 8.4 和 Redis。
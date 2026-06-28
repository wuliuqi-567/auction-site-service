# 在线拍卖平台

一个前后端分离的在线拍卖网站，支持用户注册、发布拍品、实时竞价、订单管理等完整功能。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 2.7 + MyBatis-Plus + JWT |
| 前端 | Vue 2 + Element UI + Vue Router + Vuex |
| 数据库 | MySQL 8.0 |
| 接口文档 | Knife4j (Swagger) |

## 功能模块

- **用户系统**：注册、登录、个人信息管理（JWT 认证）
- **拍卖品管理**：发布、编辑、取消、分类浏览、关键词搜索
- **竞价系统**：实时出价、自动校验最低出价、出价记录、被超越通知
- **定时调度**：自动开启/结束拍卖、自动确定中标者
- **订单系统**：中标后生成订单 → 付款 → 发货 → 确认收货
- **通知系统**：出价超越通知、中标通知

## 快速启动

### 1. 数据库初始化

```bash
mysql -u root -p < backend/src/main/resources/schema.sql
```

### 2. 启动后端

```bash
cd backend
# 修改 application.yml 中的数据库连接信息（用户名/密码）
mvn spring-boot:run
```

后端默认运行在 `http://localhost:8080/api`

### 3. 启动前端

```bash
cd frontend
npm install
npm run serve
```

前端默认运行在 `http://localhost:8081`，自动代理 `/api` 到后端。

### 4. 访问

- 前端页面：http://localhost:8081
- 接口文档：http://localhost:8080/api/doc.html
- 默认管理员：admin / admin（BCrypt 加密，需在数据库中确认密码）

## 项目结构

```
auction-site/
├── backend/                          # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/auction/
│       ├── AuctionApplication.java   # 启动类
│       ├── config/                   # 配置（跨域、拦截器、定时任务）
│       ├── controller/               # 控制器
│       ├── dto/                      # 数据传输对象
│       ├── entity/                   # 实体类
│       ├── mapper/                   # MyBatis Mapper
│       ├── service/                  # 服务接口
│       ├── service/impl/             # 服务实现
│       └── util/                     # 工具类（JWT、统一返回、异常处理）
│
└── frontend/                         # Vue 2 前端
    ├── package.json
    ├── vue.config.js
    └── src/
        ├── api/                      # API 请求封装
        ├── router/                   # 路由配置
        ├── store/                    # Vuex 状态管理
        └── views/                    # 页面组件
            ├── Layout.vue            # 布局（导航栏 + 内容区）
            ├── Home.vue              # 首页（分类、热门、最新）
            ├── Login.vue             # 登录
            ├── Register.vue          # 注册
            ├── ItemDetail.vue        # 拍卖品详情 + 出价
            ├── Search.vue            # 搜索结果
            ├── Publish.vue           # 发布拍卖品
            ├── MyItems.vue           # 我的拍卖品
            ├── MyBids.vue            # 我的出价记录
            ├── Orders.vue            # 订单管理
            └── Profile.vue           # 个人中心
```

## API 接口总览

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 用户 | POST | /user/login | 登录 |
| 用户 | POST | /user/register | 注册 |
| 用户 | GET | /user/info | 获取当前用户信息 |
| 用户 | PUT | /user/update | 更新用户信息 |
| 分类 | GET | /category/list | 获取所有分类 |
| 拍卖品 | POST | /item/add | 发布拍卖品 |
| 拍卖品 | GET | /item/detail/{id} | 获取详情 |
| 拍卖品 | GET | /item/search | 搜索拍卖品 |
| 拍卖品 | GET | /item/my | 我的拍卖品 |
| 拍卖品 | PUT | /item/update/{id} | 更新拍卖品 |
| 拍卖品 | PUT | /item/cancel/{id} | 取消拍卖 |
| 拍卖品 | GET | /item/hot | 热门拍卖品 |
| 出价 | POST | /bid/place | 出价竞拍 |
| 出价 | GET | /bid/item/{id} | 拍品出价记录 |
| 出价 | GET | /bid/my | 我的出价记录 |
| 订单 | POST | /order/create/{id} | 创建订单 |
| 订单 | GET | /order/buy | 我买到的 |
| 订单 | GET | /order/sell | 我卖出的 |
| 订单 | PUT | /order/pay/{id} | 付款 |
| 订单 | PUT | /order/ship/{id} | 发货 |
| 订单 | PUT | /order/confirm/{id} | 确认收货 |

## 拍卖流程

```
卖家发布拍品 → 拍卖开始 → 买家出价竞拍 → 拍卖结束
  → 系统确定中标者 → 生成订单 → 买家付款 → 卖家发货 → 买家确认收货
```

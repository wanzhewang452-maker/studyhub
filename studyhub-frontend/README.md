# StudyHub 前端

面向个人学习管理的 Vue 3 工作台。使用 Vite、Vue Router、Pinia、Axios 和 Element Plus，对接同仓库的 Spring Boot 后端。

## 本地启动

需要 Node.js 20.19+（20.x）或 22.12+，以及 npm。先用现有方式启动 Spring Boot 和它依赖的 MySQL、Redis。要测试更换头像，后端还需配置 OSS 凭证。

```sh
cd studyhub-frontend
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`。默认后端为 `http://localhost:8080`。后端地址不同时，把 `.env.example` 复制为 `.env.local`，修改 `STUDYHUB_BACKEND_URL` 后重启 Vite。这个配置只供开发与预览服务器使用。OSS 凭证保存在后端环境中。

## 目录

| 位置 | 用途 |
| --- | --- |
| `src/views/` | 登录、注册、概览、任务、目标、记录、统计、个人中心 |
| `src/api/` | 各业务接口、统一认证与错误处理、分页格式 |
| `src/stores/` | 登录会话、个人资料、头像、统计 |
| `src/router/` | 页面路由、登录守卫 |
| `src/layouts/`、`src/components/` | 工作台布局、对话框、列表和统计卡片 |
| `src/composables/`、`src/utils/` | 分页状态、统计加载、数据格式化 |
| `src/assets/` | 全局主题和响应式布局 |
| `docs/API.md` | 后端接口、数据格式和错误状态 |

数据链路示例：`Records.vue` 收集输入，`api/record.js` 调用 Axios，`api/request.js` 加入 JWT，Vite 代理把 `POST /api/records` 转发到 Spring Boot 的 `POST /records`。创建成功后刷新记录、目标与统计。登录凭证使用 `localStorage` 的 `studyhub_token`。头像上传后重新查询 `/users/me`，顶部栏和个人中心共享资料。

## 构建与 Nginx

```sh
npm run build
npm run preview
```

构建产物在 `dist/`。预览服务器使用与开发相同的代理。生产环境将 `dist/` 放到 Nginx 静态目录，参考以下站点配置。生产后端地址修改 `proxy_pass`。浏览器从前端域名访问页面和 API，因此代理方案下无需给 Spring Boot 添加跨域配置。

```nginx
server {
    listen 80;
    server_name studyhub.example.com;
    root /srv/studyhub/dist;
    index index.html;

    location ~ ^/api/(users|tasks|goals|records|statistics)(/|$) {
        client_max_body_size 10m;
        rewrite ^/api(/.*)$ $1 break;
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_set_header Authorization $http_authorization;
    }

    location /api/ {
        return 404;
    }

    location /assets/ {
        try_files $uri =404;
    }

    location / {
        try_files $uri $uri/ /index.html;
    }
}
```

## 功能范围

- 登录、注册、退出、刷新恢复会话与用户资料。
- 任务创建、编辑、完成、删除、搜索、状态筛选与分页。
- 目标创建、编辑、搜索、分页与进度。
- 学习记录创建、关联目标、搜索、筛选、分页和删除。
- 概览、最近记录、统计、计划时长与完成时长对比。
- 个人资料、默认头像和 OSS JPG/PNG 更换。

目标删除、记录编辑、按日期统计及个人资料编辑受现有 API 范围限制。进度使用实际数据，百分比超过 100% 时数字按实显示，进度条按 100% 显示。

## 联调验证

- 实际执行 `npm install`、`npm run dev`、`npm run build`。
- Chrome 连接实际 Spring Boot、MySQL、Redis 和 OSS，验证注册、登录、错误密码、JWT 请求头、刷新会话、退出和无效令牌处理。
- 验证任务管理、目标管理、学习记录的编辑或删除流程，以及搜索、分页、状态和目标筛选。新增记录后目标进度为 25%，删除后按剩余的 5 分钟更新为 4.17%。
- 验证 JPG/PNG 两次上传、文件格式和大小限制、两处头像同步、新图加载和旧图 404。
- 使用两个测试账号验证跨用户访问被后端拒绝。后端对此返回 404，额外在浏览器模拟了一次 403，验证前端提示权限不足并保留登录状态。
- 验证 375 像素宽手机视口的导航和布局。浏览器没有未处理的脚本异常，登录与刷新各只请求一次用户资料。

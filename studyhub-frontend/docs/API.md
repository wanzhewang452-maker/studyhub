# StudyHub API 对接

已检查 Controller、DTO、VO、Service、Mapper、Security 和应用配置。Spring Boot 默认端口为 `8080`。下表使用后端原始路径。浏览器通过同源 `/api` 请求，Vite 或 Nginx 转发时去掉此前缀，避免 API 路径与页面路由冲突。

| 方法 | 后端路径 | 请求参数 | `data` 类型 | JWT |
| --- | --- | --- | --- | --- |
| POST | `/users/register` | JSON `username`, `password`, 可选 `age` | `null` | 否 |
| POST | `/users/login` | JSON `username`, `password` | JWT 字符串 | 否 |
| GET | `/users/me/id` | 无 | 用户 ID | 是 |
| GET | `/users/me` | 无 | `id`, `username`, `age`, `avatarUrl` | 是 |
| PUT | `/users/me/avatar` | multipart 的 `file` | OSS 对象键。随后用 `/users/me` 获取 `avatarUrl` | 是 |
| GET | `/tasks` | 查询参数 `page`, `pageSize`, `title`, `done` | 任务分页 | 是 |
| POST | `/tasks` | JSON `title` | `null` | 是 |
| PUT | `/tasks/{id}` | JSON `title` 或 `done`，至少提供一个 | `null` | 是 |
| DELETE | `/tasks/{id}` | 路径参数 `id` | `null` | 是 |
| POST | `/goals` | JSON `title`, `targetMinutes` | 新目标 ID | 是 |
| POST | `/goals/page` | JSON `page`, `pageSize`, `title` | 目标分页 | 是 |
| PUT | `/goals/{goalId}` | JSON `title`, `targetMinutes`，都必填 | `null` | 是 |
| POST | `/records` | JSON `goalId`, `title`, `durationMinutes` | 新记录 ID | 是 |
| POST | `/records/page` | JSON `page`, `pageSize`, `title`, `goalId` | 记录分页 | 是 |
| DELETE | `/records/{recordId}` | 路径参数 `recordId` | `null` | 是 |
| GET | `/statistics/overview` | 无 | 学习统计 | 是 |

成功响应为 `{ code: 200, message, data }`。分页结构为 `{ list, total }`，返回的 `total` 对应筛选结果的总数。默认 `page=1`、`pageSize=10`，每页最多 100 条。空页返回空数组。列表按 ID 降序。任务包含 `id`, `title`, `done`, `createdAt`, `updatedAt`；目标包含 `id`, `title`, `targetMinutes`, `completedMinutes`, `createdAt`, `updatedAt`；记录包含 `id`, `goalId`, `title`, `durationMinutes`, `createdAt`, `updatedAt`。统计字段为 `totalStudyMinutes`, `totalRecordCount`, `totalGoalCount`, `completedGoalCount`, `totalTargetMinutes`, `totalCompletedMinutes`, `overallProgress`。

注册用户名上限 255 字符，密码 8–20 字符且 UTF-8 最大 72 字节，年龄可选，范围 1–150。任务、目标和记录标题上限 200 字符。时长为正整数，目标时长不能调低至已完成时长以下。头像由后端验证内容，支持 JPG/PNG，最大 5 MiB。所有受保护接口通过 JWT 判断归属。

校验失败返回 400。缺失或无效认证返回 401，登录密码错误也返回 401。403 保留会话。不存在的用户或业务数据返回 404，跨用户修改、删除及绑定目标同样可能返回 404。重复注册返回 409。500 显示统一前端提示。Spring Security 返回的错误不一定包含 `Result`，前端也识别 HTTP 状态。

现有业务未提供删除目标、编辑记录、按日期聚合统计、修改个人资料或删除头像接口。前端不调用 `/oss` 和 `/redis` 下的后端实验接口。目标名称通过当前用户的目标分页加载。查询记录和筛选仍由后端完成。

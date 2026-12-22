# 363 旅行社智能管理系统

## 范围与技术栈

- 课题：基于 Spring Boot+Vue 的旅行社智能管理系统设计与实现，导师朱辉。
- 用户要求严格使用 Java 25、Spring Boot 4.1、Vue 3.5、PostgreSQL 18。
- 已进入业务开发阶段，仅在用户要求的模块内修改，保留其他学习进度。
- 项目文档使用中文，文件编码为 UTF-8。
- 开发前读取项目根目录、当前目录适用的 AGENTS.md，保留已有规则。
- 使用 development-skills 处理项目工作，按范围选择最小修改。

## 文件职责

- `env.zsh`：将当前终端接入本机工具链，不修改全局终端配置。
- `scripts/check-env.zsh`：检查实际运行版本和数据库连接，不修改数据。
- `检查环境.command`：供 Finder 双击调用环境检查。
- `docs/environment.md`：环境安装和使用教程。
- `frontend/src/App.vue` 管理页面导航，`frontend/src/components/` 负责目的地、线路与客流视图，`frontend/src/api/` 负责业务接口。
- `backend/src/main/java/com/tourpilot/` 的 controller、service、repository、client 分别承担请求、业务、数据库和外部服务调用。
- `scripts/prepare-beihai.py` 处理本地附件，`docs/tourism-data-sources.md` 登记统计资料。未经授权不得上传北海明细或包含明细的构建产物。
- 界面参考 Apple 人机界面指南。保留键盘操作、暗色模式、安全区和减少动态效果支持。

## 源码与模块检查

- 交付可维护源码，每行一条语句，每个变量独立声明。
- 条件和循环使用语言要求的块结构；Java、JavaScript 使用大括号。
- 复杂对象、异常处理、模板和样式展开书写，不手工压缩源码。
- 函数承担单一职责，避免机械拆分和无依据的抽象。
- 对新增或修改的页面、组件、后端模块逐个检查。
- 分别报告格式、职责与命名、异常与边界、验证结果、剩余问题。
- 用户指定页面时，只处理该页和必要依赖。
- 纯格式调整与行为重构应可单独审查。

## 检查命令

- Shell 语法：分别运行 `zsh -n env.zsh`、`zsh -n scripts/check-env.zsh`、`zsh -n 检查环境.command`。
- 环境检查：`./scripts/check-env.zsh`。
- 文档检查：使用 development-skills:align-docs 的 `check_docs.py` 检查项目根目录。
- 在根目录运行 `source ./env.zsh`。前端在 `frontend/` 执行 `npm run build`，后端在 `backend/` 执行 `mvn package`，本地缓存齐全时可加 `-o`。
- 启动脚本检查 `zsh -n 启动演示.command`。前端尚无独立格式检查、lint 和测试脚本，按 README 手动检查各页面和异常分支。
- 不关闭检查，不滥加忽略项，不删除有效测试来制造通过结果。
- 缺少检查工具时记录缺口，获得相应配置任务授权后接入。
- 未运行的检查必须明确标注，不把环境检查写成业务测试通过。

## 权限与交付

- 只修改本次要求的内容，保留无关文件和用户改动。
- 不写入凭证；本机配置放在忽略的本地文件或用户环境目录。
- 未经授权不提交、推送、发布或修改生产数据。
- 外部浏览器默认使用 Google Chrome，不使用 Safari。
- 完成后按适用标准检查，说明结果和剩余问题。
- [README.md](README.md) 是使用入口，[docs/ATLAS.md](docs/ATLAS.md) 是文档索引。

---
type: entrypoint
description: TourPilot 的本机启动、答辩演示、数据来源与开发环境入口。
---

# 天堂旅行团 tourpilot

毕业课题为“基于 Spring Boot+Vue 的旅行社智能管理系统设计与实现”，题库总序号 363，导师朱辉。

## 本机演示

在已配置过的 Mac 上双击 [启动演示.command](启动演示.command)，保持终端打开。脚本复用已运行的服务，必要时使用本地 Maven 缓存构建并启动 Spring Boot，再运行 Vite，使用 Chrome 打开 [天堂旅行团 tourpilot](http://127.0.0.1:5173/)。按回车只结束脚本自己启动的服务。首次安装前端依赖需在加载环境后进入 `frontend` 执行 `npm ci`。如需数据库账号，沿用本机 `DB_USERNAME` 和 `DB_PASSWORD`，勿将凭证写入文件。

1. 打开「目的地」，从桂林点「点击详情」，进入桂林历年客流。在 2024 年对照人次和花费，前者南宁排第一，后者桂林排第一。
2. 在「客流分析」选择北海，点 2025 年 7 月看广东的 126.59 万人天。切换固定四地解释比较范围。切至三亚的同月对照，点月报原文可核实来源，访问外部来源需要网络。
3. 在主导航的 Roam China 中筛选南京，查看演示团期和天数核验提示。出发日和预算需同时匹配同一个团期。通过主导航切到 Roam the World 可看海外参考行程，暂无开团或报价。线路页小天使只在本地筛选。「旅行助手」通过本地后端提供单次问答，暂不查询团期。团期按查询时点筛选，容量只代表计划总人数。此版只读，不办理报名。若后端或数据库不可用，目的地与历史统计仍可单独展示。

前端使用 Vue 3.5，界面参考 [Apple 人机界面指南](https://developer.apple.com/design/human-interface-guidelines/materials)。前端开发命令为 `cd frontend` 后执行 `npm run dev -- --host 127.0.0.1 --port 5173 --strictPort`，构建命令为 `npm run build`。后端在 `backend` 目录执行 `mvn spring-boot:run -Dspring-boot.run.arguments=--server.address=127.0.0.1`。Vite 把 `/api` 请求转给本机 8080 端口。

## 真实数据与演示库

详见[旅游数据来源与使用登记表](docs/tourism-data-sources.md)。广西年鉴、三亚月报和北海客源地表共 354 条观测，均从本地数据快照读取。北海附件和生成文件不进入版本库。若换机，需要用已获授权的原始工作簿在项目根目录执行以下命令，再重新启动前端。

```zsh
python3 scripts/prepare-beihai.py "$HOME/Downloads/1_北海市旅游大数据平台建设服务项目信息.xlsx"
```

未导入附件时，只有北海分析页提示缺数据。导入后的 `dist` 含本地明细，仅用于本机演示。未接入 Agent 或 RAG 检索。

## 使用环境

在项目目录的终端执行以下命令，将当前终端切换到毕设工具链：

```zsh
source ./env.zsh
```

执行以下命令，检查 Java、Node.js、Maven 和数据库：

```zsh
./scripts/check-env.zsh
```

也可以在 Finder 中双击 [检查环境.command](检查环境.command)。双击检查在独立终端运行，不会切换另一个已打开终端的环境。

环境入口使用本机已安装的工具。Java、Node.js 安装包和 PostgreSQL 数据目录不存入项目。

## 继续阅读

- [环境搭建教程](docs/environment.md)：了解各工具作用、安装步骤、版本切换和数据库管理。
- [项目规则](AGENTS.md)：开发前读取源码格式、检查要求和权限限制。
- [文档索引](docs/ATLAS.md)：查找项目说明与维护规则。

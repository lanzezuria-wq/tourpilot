---
type: guide
description: 解释 363 项目所用开发工具、本机安装方式、环境变量和数据库管理。
---

# 环境搭建教程

开发环境负责运行程序、安装依赖和保存数据。项目通过 `env.zsh` 选择本机工具；业务源码以后放在这个项目目录。

## 每个工具做什么

| 工具 | 作用 | 版本要求 |
| --- | --- | --- |
| JDK | `javac` 将 Java 源码编译为字节码，`java` 运行程序 | Java 25 |
| Maven | 下载 Java 依赖、运行测试、构建后端 | 当前沿用 3.9.9 |
| Spring Boot | Java 后端框架，在后端构建文件中声明依赖 | 4.1 系列 |
| Node.js 与 npm | 运行前端构建工具、安装前端依赖 | 本机环境选用 Node.js 24 |
| Vue | 构建前端页面，在前端依赖清单中声明 | 3.5 系列 |
| PostgreSQL | 持久保存用户、路线、团期和报名等业务数据 | 18 系列 |

Spring Boot 和 Vue 是项目依赖。后续创建项目时才会加入 `pom.xml` 和 `package.json`，本次没有创建这些文件。

## 本次实际搭建步骤

### 1. 检查已有环境

先查看版本和安装位置，确认哪些工具需要补充：

```zsh
java -version
/usr/libexec/java_home -V
mvn -version
node --version
npm --version
command -v psql
```

本次搭建前，默认 Java 为 17，Node.js 为 22.4，Maven 为 3.9.9，尚未安装 PostgreSQL 18。

### 2. 独立安装 Java 25

从 [Eclipse Temurin 官方下载页](https://adoptium.net/temurin/releases/?version=25) 选择 JDK 25、macOS、aarch64、JDK 和压缩包。

本机是 Apple Silicon，需要 aarch64 安装包。Intel Mac 应选择 x64。

下载后先对照发布页的 SHA-256 校验值，再解压安装。本次使用 Temurin 25.0.5+8。

在安装包所在目录执行以下命令，可以计算本次 JDK 安装包的校验值，再与官方值逐字比较：

```zsh
shasum -a 256 OpenJDK25U-jdk_aarch64_mac_hotspot_25.0.5_8.tar.gz
```

安装后的 Java 可执行文件位于以下位置：

```text
$HOME/.local/share/grad-363/jdk/Contents/Home/bin/java
```

`JAVA_HOME` 指向 JDK 根目录，即 `Contents/Home`。将它的 `bin` 放在 `PATH` 前面，当前终端就会优先使用 Java 25。

### 3. 独立安装 Node.js 24

从 [Node.js 官方下载页](https://nodejs.org/en/download) 选择 Node.js 24、macOS、ARM64 压缩包。

对照该版本的 `SHASUMS256.txt` 校验安装包，再解压到用户工具目录。本次安装 24.22.2，随附 npm 11.19.1。

安装后的可执行文件位于以下位置：

```text
$HOME/.local/share/grad-363/node/bin/node
$HOME/.local/share/grad-363/node/bin/npm
```

原来的 Node.js 22.4 继续保留。新终端默认仍使用原配置，加载项目环境后才切换到 24。

### 4. 安装 PostgreSQL 18

本次通过 Homebrew 安装指定主版本：

```zsh
brew install postgresql@18
```

Homebrew 同时安装所需依赖，并初始化数据库集群。集群是 PostgreSQL 保存数据库和运行配置的目录。

本次安装 PostgreSQL 18.6，工具位于 `/opt/homebrew/opt/postgresql@18/bin`，数据集群位于 `/opt/homebrew/var/postgresql@18`。

服务配置只监听 `127.0.0.1`，通过以下命令启动并设置登录后自动运行：

```zsh
brew services start postgresql@18
```

新机器上首次配置时，可以创建项目开发库：

```zsh
/opt/homebrew/opt/postgresql@18/bin/createdb --encoding=UTF8 travel_agency_363
```

这台机器上的开发库已经创建，不需要重复执行 `createdb`。数据库与业务表不同，目前开发库没有业务表。

### 5. 用环境文件选择工具

本机工具链配置保存在以下文件中：

```text
$HOME/.local/share/grad-363/env.zsh
```

项目根目录的 `env.zsh` 会加载该文件。其中的环境变量分别负责：

| 变量 | 含义 |
| --- | --- |
| `JAVA_HOME` | 告诉 Maven 和 Java 工具使用哪个 JDK |
| `PATH` | 从左到右查找命令，靠前的工具版本优先 |
| `PGHOST`、`PGPORT` | PostgreSQL 地址和端口 |
| `PGDATABASE` | `psql` 默认连接的数据库 |

`source` 会在当前终端执行文件，让环境变量留在当前终端中。直接运行一个子进程脚本，无法切换父终端的环境。

进入项目目录后执行：

```zsh
source ./env.zsh
```

换一台机器后，需要先安装工具并建立本机环境文件。也可以通过 `GRAD363_ENV_FILE` 指向自己的环境文件；不要把密码写入项目文件。

## 自己检查环境

运行以下命令，检查真正被当前终端选中的版本与路径：

```zsh
source ./env.zsh
command -v java
java --version
mvn -version
node --version
npm --version
psql --version
```

`psql --version` 显示客户端版本。要确认实际连接的服务器版本与数据库，运行：

```zsh
psql -X -c "SELECT current_database(), version();"
```

项目的检查脚本将这些关键检查合在一起：

```zsh
./scripts/check-env.zsh
```

## 数据库日常操作

以下命令显示服务状态：

```zsh
brew services list
```

以下命令分别启动或停止数据库，会影响正在连接这个实例的程序：

```zsh
brew services start postgresql@18
brew services stop postgresql@18
```

加载项目环境后，执行 `psql` 进入开发库，输入 `\q` 退出。

## 已验证的范围

2026-11-11 已完成 Java 25 编译运行、Maven 获取 Spring Boot 4.1.2、Vue 3.5.45 临时项目构建，以及 PostgreSQL 18 中文读写与事务回滚验证。

这些结果证明本机工具链可用。业务应用尚未建立，因此业务测试、业务构建和应用端到端检查尚未运行。

## 本次遇到的依赖问题

Homebrew 安装 PostgreSQL 时切换了 ICU 通用链接，旧 Node.js 22.4 因找不到 ICU 74 动态库而无法启动。本次恢复了通用链接指向原 ICU 74.2，PostgreSQL 使用独立的 ICU 79 链接；随后确认旧 Node.js 和 PostgreSQL 均能启动。

遇到类似问题，应先检查报错中的库名、原安装目录和链接目标。不同 ICU 主版本存在兼容性差异，不能直接把新库重命名成旧库名。

## 官方参考

- [Spring Boot 系统要求](https://docs.spring.io/spring-boot/system-requirements.html)：核对 JDK 与 Maven 兼容范围。
- [Vue 快速开始](https://vuejs.org/guide/quick-start.html)：了解 Vue 与前端构建工具的关系。
- [Vite 安装要求](https://vite.dev/guide/)：核对 Node.js 版本要求。
- [Homebrew PostgreSQL 18](https://formulae.brew.sh/formula/postgresql@18)：查看安装方式和数据目录说明。

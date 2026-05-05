# Repository Guidelines / 仓库指南

## Project Structure & Module Organization / 项目结构与模块组织

This is a Java 8 Maven batch application. Source code lives in `src/main/java/com/example/autobatch`.
这是一个 Java 8 Maven 批处理应用，源码位于 `src/main/java/com/example/autobatch`。

- `config`: configuration loading and runtime config models. / 配置加载与运行时配置模型。
- `sql`: SQL script loading, execution, and per-customer tasks. / SQL 脚本加载、执行和按客户处理的任务。
- `excel`: Excel report generation. / Excel 报告生成。
- `mail`: notification delivery. / 邮件通知发送。
- `model`, `util`: result objects and shared helpers. / 结果对象与通用工具。

Runtime files are in `config/`, including `app.properties`, `app-sqlite.properties`, `customers.csv`, and `sql1.sql` to `sql3.sql`.
运行配置文件位于 `config/`，包括 `app.properties`、`app-sqlite.properties`、`customers.csv` 以及 `sql1.sql` 到 `sql3.sql`。

Generated files belong in `target/` and reports in `output/`; do not edit compiled classes or packaged jars.
生成文件放在 `target/`，报告放在 `output/`；不要编辑编译后的 class 或 jar。

## Build, Test, and Development Commands / 构建、测试与开发命令

- `mvn package`: compile and build `target/auto-batch-1.0.0.jar`. / 编译并生成 `target/auto-batch-1.0.0.jar`。
- `mvn test`: run the Maven test phase. / 执行 Maven 测试阶段。
- `java -jar target/auto-batch-1.0.0.jar SQLITE_TEST config/app-sqlite.properties`: run with the local SQLite config. / 使用本地 SQLite 配置运行。
- `java -jar target/auto-batch-1.0.0.jar XXX`: run with default `config/app.properties`. / 使用默认 `config/app.properties` 运行。

## Coding Style & Naming Conventions / 代码风格与命名规范

Use Java 8-compatible code and the existing package layout. Keep classes focused on one responsibility.
使用兼容 Java 8 的代码，并遵循现有包结构。每个类应保持职责单一。

Use 4-space indentation, same-line braces, `PascalCase` for classes, `camelCase` for methods and fields, and uppercase constants.
使用 4 空格缩进，左大括号不换行；类名用 `PascalCase`，方法和字段用 `camelCase`，常量用大写。

SQL sections are separated with `-- //@`; optional labels use `-- name: descriptive_name`.
SQL 片段使用 `-- //@` 分隔；可选名称使用 `-- name: descriptive_name`。

## Testing Guidelines / 测试指南

Add tests under `src/test/java` with package paths mirroring `src/main/java`.
测试代码放在 `src/test/java`，包路径应与 `src/main/java` 对应。

Name tests after the class under test, for example `SqlFileLoaderTest`.
测试类按被测类命名，例如 `SqlFileLoaderTest`。

Prioritize SQL parsing, configuration loading, CSV handling, and report output behavior. Put small fixtures in `src/test/resources` if needed.
优先覆盖 SQL 解析、配置加载、CSV 读取和报告输出行为。如需测试数据，放在 `src/test/resources`。

## Commit & Pull Request Guidelines / 提交与 Pull Request 指南

This checkout has no Git history, so use concise imperative commit messages such as `Add SQLite config validation`.
当前目录没有 Git 历史，因此建议使用简洁的祈使句提交信息，例如 `Add SQLite config validation`。

Pull requests should include the problem, change summary, test results (`mvn test` or `mvn package`), and notes for config, database, or mail changes.
PR 应包含问题说明、变更摘要、测试结果（`mvn test` 或 `mvn package`），以及配置、数据库或邮件行为变更说明。

## Security & Configuration Tips / 安全与配置提示

Do not commit real database passwords, SMTP credentials, customer data, or generated SQLite WAL/SHM files.
不要提交真实数据库密码、SMTP 凭据、客户数据，或生成的 SQLite WAL/SHM 文件。

Use local config overrides for development and keep production values outside source control.
开发时使用本地配置覆盖，生产环境配置应保留在源码管理之外。

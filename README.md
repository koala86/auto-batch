# auto-batch

Java 8 batch program for SQL Server 2012.

## Build

```bash
mvn package
```

The executable jar is generated under `target/auto-batch-1.0.0.jar`.

## Run

Place `config` next to the jar and run (first argument is no longer needed):

```bash
java -jar auto-batch-1.0.0.jar
```

Optionally specify a custom config file path:

```bash
java -jar auto-batch-1.0.0.jar config/app-sqlite.properties
```

The result file is:

```text
output/インデックス再構築_yyyyMMddHHmmss.xlsx
```

## SQL Files

Use `config/sql1.sql`, `config/sql2.sql`, and `config/sql3.sql`.

Multiple SQL statements in one file are separated by:

```sql
-- //@
```

Optional SQL name:

```sql
-- name: check_count
SELECT
    COUNT(*) AS cnt
FROM
    dbo.SomeTable;

-- //@

-- name: check_detail
SELECT
    *
FROM
    dbo.SomeTable;
```

Each customer runs:

```text
sql1.sql -> sql2.sql -> sql1.sql -> sql3.sql
```

Only the two `sql1.sql` executions are written to Excel.

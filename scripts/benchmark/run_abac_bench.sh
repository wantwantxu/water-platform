#!/usr/bin/env bash
# =============================================================
# ABAC 压测一键运行脚本
# 自动寻找 PostgreSQL JDBC 驱动并编译、运行压测程序。
#
# 用法：
#   ./run_abac_bench.sh                                # 默认 1000 并发
#   ./run_abac_bench.sh --explain                      # 先看执行计划
#   ./run_abac_bench.sh --scope-mode=large --iterations=200
#   ./run_abac_bench.sh --threads=2000 --pool-size=200  # 更高并发
#
# 可用环境变量：
#   JAVA_BIN / JAVAC_BIN  指定 JDK（默认用 PATH 中的 java/javac）
#   PG_JAR                指定 postgresql-42.x.jar 路径
#
# 结果解读：
#   QPS       越高越好；重点看不同 --scope-mode 下的衰减幅度
#   P50       典型请求延迟；大范围授权(P95/P99)若明显劣于小范围说明 semi-join 退化
#   P99       长尾延迟；若远超 P50，重点排查连接池排队与 PG max_connections
#   失败数     非 0 时优先检查连接池容量、SQL 超时和 max_connections
# =============================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BUILD_DIR="$SCRIPT_DIR/.build"
mkdir -p "$BUILD_DIR"

JAVA_BIN="${JAVA_BIN:-java}"
JAVAC_BIN="${JAVAC_BIN:-javac}"

# 自动寻找 PostgreSQL JDBC 驱动（优先 Maven 本地仓库中版本最高的）
if [ -z "${PG_JAR:-}" ]; then
    PG_JAR="$(find "$HOME/.m2/repository/org/postgresql/postgresql" \
        -name 'postgresql-*.jar' ! -name '*sources*' ! -name '*javadoc*' \
        2>/dev/null | sort -V | tail -n 1 || true)"
fi
if [ -z "${PG_JAR:-}" ] || [ ! -f "$PG_JAR" ]; then
    echo "错误：未找到 PostgreSQL JDBC 驱动，请设置 PG_JAR=/path/to/postgresql-42.x.jar" >&2
    exit 1
fi

# Windows (Git Bash) 下 Java 需要 Windows 风格路径与分号分隔符
if [ "${OS:-}" = "Windows_NT" ] && command -v cygpath >/dev/null 2>&1; then
    SRC="$(cygpath -w "$SCRIPT_DIR/AbacStressBenchmark.java")"
    OUT="$(cygpath -w "$BUILD_DIR")"
    CP="$(cygpath -w "$BUILD_DIR");$(cygpath -w "$PG_JAR")"
else
    SRC="$SCRIPT_DIR/AbacStressBenchmark.java"
    OUT="$BUILD_DIR"
    CP="$BUILD_DIR:$PG_JAR"
fi

echo "驱动: $PG_JAR"
echo "编译: AbacStressBenchmark.java"
"$JAVAC_BIN" -encoding UTF-8 -cp "$PG_JAR" -d "$OUT" "$SRC"

echo "运行: $*"
exec "$JAVA_BIN" -Xss512k -cp "$CP" AbacStressBenchmark "$@"

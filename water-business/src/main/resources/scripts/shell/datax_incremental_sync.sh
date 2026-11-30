#!/bin/bash

# ===============================================
# 文件名: datax_incremental_sync.sh
# 用途: 每5分钟增量同步 ST_PPTN_R / ST_RIVER_R / ST_RSVR_R 三张表
# 增量依据: TM 字段（时间戳，主键之一）
# ===============================================
set -u
umask 077

export PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin:/usr/local/java/bin:/opt/jdk/bin:/usr/java/bin:/opt/datax/bin:$PATH
export JAVA_HOME="${JAVA_HOME:-/usr/java/default}"

: "${DATAX_HOME:?请设置 DATAX_HOME}"
: "${SQLSERVER_JDBC_URL:?请设置 SQLSERVER_JDBC_URL}"
: "${SQLSERVER_USERNAME:?请设置 SQLSERVER_USERNAME}"
: "${SQLSERVER_PASSWORD:?请设置 SQLSERVER_PASSWORD}"
: "${POSTGRESQL_JDBC_URL:?请设置 POSTGRESQL_JDBC_URL}"
: "${POSTGRESQL_USERNAME:?请设置 POSTGRESQL_USERNAME}"
: "${POSTGRESQL_PASSWORD:?请设置 POSTGRESQL_PASSWORD}"

JOB_DIR="$DATAX_HOME/job"
LOG_DIR="$DATAX_HOME/logs"
STATE_DIR="$DATAX_HOME/state"
STATE_FILE="$STATE_DIR/last_sync_time.txt"
DEFAULT_START_TIME="${DEFAULT_START_TIME:-2025-01-01 00:00:00}"

mkdir -p "$LOG_DIR" "$STATE_DIR" "$JOB_DIR"

if [ -f "$STATE_FILE" ]; then
    LAST_SYNC_TIME=$(cat "$STATE_FILE")
else
    LAST_SYNC_TIME="$DEFAULT_START_TIME"
    echo "$LAST_SYNC_TIME" > "$STATE_FILE"
fi

CURRENT_END_TIME=$(date -d "1 minute ago" "+%Y-%m-%d %H:%M:%S")
LOG_FILE="$LOG_DIR/incremental_sync_$(date +%Y%m%d_%H%M%S).log"

echo "========== 增量同步开始 $(date '+%Y-%m-%d %H:%M:%S') ==========" >> "$LOG_FILE"
echo "上次同步时间: $LAST_SYNC_TIME" >> "$LOG_FILE"
echo "本次同步范围: $LAST_SYNC_TIME ~ $CURRENT_END_TIME" >> "$LOG_FILE"

PPTN_JOB="$JOB_DIR/temp_pptn_$$.json"
RIVER_JOB="$JOB_DIR/temp_river_$$.json"
RSVR_JOB="$JOB_DIR/temp_rsvr_$$.json"

python - "$PPTN_JOB" "$RIVER_JOB" "$RSVR_JOB" "$LAST_SYNC_TIME" "$CURRENT_END_TIME" <<'PY'
import json
import os
import sys

paths = sys.argv[1:4]
start_time = sys.argv[4]
end_time = sys.argv[5]
tables = ["ST_PPTN_R", "ST_RIVER_R", "ST_RSVR_R"]

for path, table in zip(paths, tables):
    job = {
        "job": {
            "setting": {"speed": {"channel": 3}, "errorLimit": {"record": 999999}},
            "content": [{
                "reader": {
                    "name": "sqlserverreader",
                    "parameter": {
                        "username": os.environ["SQLSERVER_USERNAME"],
                        "password": os.environ["SQLSERVER_PASSWORD"],
                        "connection": [{
                            "jdbcUrl": [os.environ["SQLSERVER_JDBC_URL"]],
                            "table": ["sichuan.dbo." + table]
                        }],
                        "column": ["*"],
                        "where": "TM >= '" + start_time + "' AND TM < '" + end_time + "'",
                        "fetchSize": 1000
                    }
                },
                "writer": {
                    "name": "postgresqlwriter",
                    "parameter": {
                        "username": os.environ["POSTGRESQL_USERNAME"],
                        "password": os.environ["POSTGRESQL_PASSWORD"],
                        "connection": [{
                            "jdbcUrl": os.environ["POSTGRESQL_JDBC_URL"],
                            "table": ["public." + table]
                        }],
                        "column": ["*"],
                        "batchSize": 1000
                    }
                }
            }]
        }
    }
    with open(path, "w") as stream:
        json.dump(job, stream, ensure_ascii=False, indent=2)
PY

if [ $? -ne 0 ]; then
    echo "生成 DataX 任务配置失败" >> "$LOG_FILE"
    rm -f "$PPTN_JOB" "$RIVER_JOB" "$RSVR_JOB"
    exit 1
fi

success=true

python "$DATAX_HOME/bin/datax.py" "$PPTN_JOB" >> "$LOG_FILE" 2>&1
if [ $? -ne 0 ]; then success=false; echo "PPTN 同步失败" >> "$LOG_FILE"; fi

python "$DATAX_HOME/bin/datax.py" "$RIVER_JOB" >> "$LOG_FILE" 2>&1
if [ $? -ne 0 ]; then success=false; echo "RIVER 同步失败" >> "$LOG_FILE"; fi

python "$DATAX_HOME/bin/datax.py" "$RSVR_JOB" >> "$LOG_FILE" 2>&1
if [ $? -ne 0 ]; then success=false; echo "RSVR 同步失败" >> "$LOG_FILE"; fi

if $success; then
    echo "所有表同步成功，更新状态文件为: $CURRENT_END_TIME" >> "$LOG_FILE"
    echo "$CURRENT_END_TIME" > "$STATE_FILE"
else
    echo "【严重】部分或全部同步失败！状态文件保持不变，下次继续从 $LAST_SYNC_TIME" >> "$LOG_FILE"
    rm -f "$PPTN_JOB" "$RIVER_JOB" "$RSVR_JOB"
    exit 1
fi

rm -f "$PPTN_JOB" "$RIVER_JOB" "$RSVR_JOB"
echo "========== 任务结束 $(date '+%Y-%m-%d %H:%M:%S') ==========" >> "$LOG_FILE"
echo "" >> "$LOG_FILE"

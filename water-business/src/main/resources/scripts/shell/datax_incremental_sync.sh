# !/bin/bash

# ===============================================
# 文件名: datax_incremental_sync.sh
# 用途: 每5分钟增量同步 ST_PPTN_R / ST_RIVER_R / ST_RSVR_R 三张表
# 增量依据: TM 字段（时间戳，主键之一）
# 最后修改: 2025-12-29
# ===============================================
export PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin:/usr/bin:/bin:/usr/local/java/bin:/opt/jdk/bin:/usr/java/bin:/opt/datax/bin:$PATH
export JAVA_HOME=/home/whss/java/jdk1.8.0_202/bin/java
# ====================== 配置区（请全部修改为你的实际值） ======================
DATAX_HOME="/home/whss/datax-web/datax"                          # DataX 安装目录
JOB_DIR="$DATAX_HOME/job"
LOG_DIR="$DATAX_HOME/logs"
STATE_DIR="$DATAX_HOME/state"
STATE_FILE="$STATE_DIR/last_sync_time.txt"       # 记录上次成功同步的结束时间

# 确保目录存在
mkdir -p "$LOG_DIR" "$STATE_DIR"

# 第一次运行的默认起始时间（根据你的数据修改）
DEFAULT_START_TIME="2025-01-01 00:00:00"

# 获取上次同步时间
if [ -f "$STATE_FILE" ]; then
    LAST_SYNC_TIME=$(cat "$STATE_FILE")
else
    LAST_SYNC_TIME="$DEFAULT_START_TIME"
    echo "$LAST_SYNC_TIME" > "$STATE_FILE"
fi

# 本次同步结束时间（当前时间提前1分钟，防止边界漏数据）
CURRENT_END_TIME=$(date -d "1 minute ago" "+%Y-%m-%d %H:%M:%S")

# 日志文件（带时间戳）
LOG_FILE="$LOG_DIR/incremental_sync_$(date +%Y%m%d_%H%M%S).log"

echo "========== 增量同步开始 $(date '+%Y-%m-%d %H:%M:%S') ==========" >> "$LOG_FILE"
echo "上次同步时间: $LAST_SYNC_TIME" >> "$LOG_FILE"
echo "本次同步范围: $LAST_SYNC_TIME ~ $CURRENT_END_TIME" >> "$LOG_FILE"

# ====================== 三个独立的临时 job 文件 ======================
# 每个表单独一个 content，避免字段混淆

# 1. ST_PPTN_R (降水表，有 drp 等字段)
PPTN_JOB="$JOB_DIR/temp_pptn_$$.json"
cat > "$PPTN_JOB" << EOF
{
  "job": {
    "setting": {"speed": {"channel": 3}, "errorLimit": {"record": 999999}},
    "content": [
      {
        "reader": {
          "name": "sqlserverreader",
          "parameter": {
            "username": "sichuan",
            "password": "Snswj1234%",
            "connection": [{"jdbcUrl": ["jdbc:sqlserver://192.168.10.250:1433;DatabaseName=sichuan"],"table": ["sichuan.dbo.ST_PPTN_R"]}],
            "column": ["*"],
            "where": "TM >= '$LAST_SYNC_TIME' AND TM < '$CURRENT_END_TIME'",
            "fetchSize": 1000
          }
        },
        "writer": {
          "name": "postgresqlwriter",
          "parameter": {
            "username": "whss",
            "password": "Sning#0226",
            "connection": [{"jdbcUrl": "jdbc:postgresql://172.18.10.106:6543/sql_syq?currentSchema=public","table": ["public.ST_PPTN_R"]}],
            "column": ["*"],
            "batchSize": 1000
          }
        }
      }
    ]
  }
}
EOF

# 2. ST_RIVER_R (河道表)
RIVER_JOB="$JOB_DIR/temp_river_$$.json"
cat > "$RIVER_JOB" << EOF
{
  "job": {
    "setting": {"speed": {"channel": 3}, "errorLimit": {"record": 999999}},
    "content": [
      {
        "reader": {
          "name": "sqlserverreader",
          "parameter": {
            "username": "sichuan",
            "password": "Snswj1234%",
            "connection": [{"jdbcUrl": ["jdbc:sqlserver://192.168.10.250:1433;DatabaseName=sichuan"],"table": ["sichuan.dbo.ST_RIVER_R"]}],
            "column": ["*"],
            "where": "TM >= '$LAST_SYNC_TIME' AND TM < '$CURRENT_END_TIME'",
            "fetchSize": 1000
          }
        },
        "writer": {
          "name": "postgresqlwriter",
          "parameter": {
            "username": "whss",
            "password": "Sning#0226",
            "connection": [{"jdbcUrl": "jdbc:postgresql://172.18.10.106:6543/sql_syq?currentSchema=public","table": ["public.ST_RIVER_R"]}],
            "column": ["*"],
            "batchSize": 1000
          }
        }
      }
    ]
  }
}
EOF

# 3. ST_RSVR_R (水库表)
RSVR_JOB="$JOB_DIR/temp_rsvr_$$.json"
cat > "$RSVR_JOB" << EOF
{
  "job": {
    "setting": {"speed": {"channel": 3}, "errorLimit": {"record": 999999}},
    "content": [
      {
        "reader": {
          "name": "sqlserverreader",
          "parameter": {
            "username": "sichuan",
            "password": "Snswj1234%",
            "connection": [{"jdbcUrl": ["jdbc:sqlserver://192.168.10.250:1433;DatabaseName=sichuan"],"table": ["sichuan.dbo.ST_RSVR_R"]}],
            "column": ["*"],
            "where": "TM >= '$LAST_SYNC_TIME' AND TM < '$CURRENT_END_TIME'",
            "fetchSize": 1000
          }
        },
        "writer": {
          "name": "postgresqlwriter",
          "parameter": {
            "username": "whss",
            "password": "Sning#0226",
            "connection": [{"jdbcUrl": "jdbc:postgresql://172.18.10.106:6543/sql_syq?currentSchema=public","table": ["public.ST_RSVR_R"]}],
            "column": ["*"],
            "batchSize": 1000
          }
        }
      }
    ]
  }
}
EOF

# ====================== 依次执行三个任务 ======================
success=true

python "$DATAX_HOME/bin/datax.py" "$PPTN_JOB" >> "$LOG_FILE" 2>&1
if [ $? -ne 0 ]; then success=false; echo "PPTN 同步失败" >> "$LOG_FILE"; fi

python "$DATAX_HOME/bin/datax.py" "$RIVER_JOB" >> "$LOG_FILE" 2>&1
if [ $? -ne 0 ]; then success=false; echo "RIVER 同步失败" >> "$LOG_FILE"; fi

python "$DATAX_HOME/bin/datax.py" "$RSVR_JOB" >> "$LOG_FILE" 2>&1
if [ $? -ne 0 ]; then success=false; echo "RSVR 同步失败" >> "$LOG_FILE"; fi

# ====================== 成功则更新状态文件 ======================
if $success; then
    echo "所有表同步成功，更新状态文件为: $CURRENT_END_TIME" >> "$LOG_FILE"
    echo "$CURRENT_END_TIME" > "$STATE_FILE"
else
    echo "【严重】部分或全部同步失败！状态文件保持不变，下次继续从 $LAST_SYNC_TIME" >> "$LOG_FILE"
    # 可选告警：curl -X POST "你的钉钉/企业微信地址" -d '{"msgtype":"text","text":{"content":"DataX 增量同步失败！"}}'
fi

# 清理临时文件
rm -f "$PPTN_JOB" "$RIVER_JOB" "$RSVR_JOB"

echo "========== 任务结束 $(date '+%Y-%m-%d %H:%M:%S') ==========" >> "$LOG_FILE"
echo "" >> "$LOG_FILE"
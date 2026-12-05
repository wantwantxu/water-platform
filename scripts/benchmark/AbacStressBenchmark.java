import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ABAC 数据范围过滤压测（数据库层）。
 *
 * 压测对象为 DataScopeInterceptor 注入到业务 SQL 中的条件：
 *   WHERE EXISTS (SELECT 1 FROM ss_sys_abac_scope abac_scope
 *                 WHERE abac_scope.scope_key = ? AND abac_scope.stcd = st_stbprp_b.stcd)
 *
 * 默认 1000 并发线程（虚拟用户），共享 100 个数据库连接（模拟应用连接池）。
 * 统计 QPS 与 P50/P90/P95/P99，并可选输出各授权范围的 EXPLAIN ANALYZE 执行计划。
 *
 * 编译（Java 8+）：
 *   javac -cp postgresql-42.x.jar AbacStressBenchmark.java
 * 运行：
 *   java -cp .:postgresql-42.x.jar AbacStressBenchmark --url=... --threads=1000
 * 完整参数见 --help，或用同目录 run_abac_bench.sh 一键运行。
 */
public final class AbacStressBenchmark {

    private static final String DEFAULT_URL = "jdbc:postgresql://127.0.0.1:5432/water_demo";
    private static final String DEFAULT_USER = "water";
    private static final String DEFAULT_PASSWORD = "water_demo_local";

    private static final String SCOPE_SQL =
            "SELECT stcd, stnm, sttp, bsnm, bscd, addvcd, rvnm "
                    + "FROM st_stbprp_b "
                    + "WHERE EXISTS (SELECT 1 FROM ss_sys_abac_scope abac_scope "
                    + "WHERE abac_scope.scope_key = ? AND abac_scope.stcd = st_stbprp_b.stcd) "
                    + "ORDER BY stcd LIMIT ?";

    private String url = DEFAULT_URL;
    private String user = DEFAULT_USER;
    private String password = DEFAULT_PASSWORD;
    private int threads = 1000;          // 并发虚拟用户数
    private int poolSize = 100;          // 实际 DB 连接数（模拟连接池）
    private int iterations = 100;        // 每线程正式查询次数
    private int warmup = 10;             // 每线程预热次数
    private int limit = 50;              // 每次查询返回行数
    private int timeoutSeconds = 30;     // 单条 SQL 超时
    private String scopeMode = "mixed";  // mixed | small | medium | large
    private boolean explain = false;
    private boolean skipCheck = false;
    private boolean help = false;

    private String[] scopeKeys;
    private ConnectionPool pool;

    public static void main(String[] args) throws Exception {
        AbacStressBenchmark bench = new AbacStressBenchmark();
        bench.parseArgs(args);
        if (bench.help) {
            bench.printHelp();
            return;
        }
        bench.run();
    }

    // ------------------------------------------------------------------
    // 参数解析
    // ------------------------------------------------------------------
    private void parseArgs(String[] args) {
        Map<String, String> options = new HashMap<String, String>();
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (!arg.startsWith("--")) {
                continue;
            }
            String body = arg.substring(2);
            int eq = body.indexOf('=');
            if (eq >= 0) {
                options.put(body.substring(0, eq), body.substring(eq + 1));
            } else if (i + 1 < args.length && !args[i + 1].startsWith("--")) {
                options.put(body, args[++i]);
            } else {
                options.put(body, "true");
            }
        }
        url = opt(options, "url", url);
        user = opt(options, "user", user);
        password = opt(options, "password", password);
        threads = intOpt(options, "threads", threads);
        poolSize = intOpt(options, "pool-size", Math.min(threads, 100));
        iterations = intOpt(options, "iterations", iterations);
        warmup = intOpt(options, "warmup", warmup);
        limit = intOpt(options, "limit", limit);
        timeoutSeconds = intOpt(options, "timeout", timeoutSeconds);
        scopeMode = opt(options, "scope-mode", scopeMode);
        explain = boolOpt(options, "explain", explain);
        skipCheck = boolOpt(options, "skip-check", skipCheck);
        help = boolOpt(options, "help", help) || boolOpt(options, "h", help);

        if (!"mixed".equals(scopeMode) && !"small".equals(scopeMode)
                && !"medium".equals(scopeMode) && !"large".equals(scopeMode)) {
            throw new IllegalArgumentException(
                    "--scope-mode 仅支持 mixed|small|medium|large，当前：" + scopeMode);
        }
        if (threads <= 0 || poolSize <= 0 || iterations <= 0 || limit <= 0) {
            throw new IllegalArgumentException("threads / pool-size / iterations / limit 必须为正整数");
        }
    }

    private static String opt(Map<String, String> options, String key, String def) {
        String value = options.get(key);
        return value == null ? def : value;
    }

    private static int intOpt(Map<String, String> options, String key, int def) {
        String value = options.get(key);
        return value == null ? def : Integer.parseInt(value);
    }

    private static boolean boolOpt(Map<String, String> options, String key, boolean def) {
        String value = options.get(key);
        return value == null ? def : Boolean.parseBoolean(value);
    }

    private void printHelp() {
        System.out.println("ABAC 数据范围过滤压测（10 万站 / 1000 并发）");
        System.out.println();
        System.out.println("参数（均支持 --key=value 或 --key value）：");
        System.out.println("  --url=JDBC_URL          数据库连接，默认 " + DEFAULT_URL);
        System.out.println("  --user=USER             默认 " + DEFAULT_USER);
        System.out.println("  --password=PWD          默认 " + DEFAULT_PASSWORD);
        System.out.println("  --threads=N             并发虚拟用户数，默认 1000");
        System.out.println("  --pool-size=N           实际 DB 连接数，默认 min(threads,100)");
        System.out.println("                          设为 1000 表示每线程独占连接，需调高 PG max_connections");
        System.out.println("  --iterations=N          每线程正式查询次数，默认 100");
        System.out.println("  --warmup=N              每线程预热次数，默认 10");
        System.out.println("  --limit=N               单次查询返回行数，默认 50");
        System.out.println("  --timeout=N             单条 SQL 超时秒数，默认 30");
        System.out.println("  --scope-mode=MODE       mixed(默认) | small | medium | large");
        System.out.println("                          small=1千站/用户, medium=1万站/用户, large=全量10万站");
        System.out.println("  --explain               压测前输出三档授权的 EXPLAIN (ANALYZE, BUFFERS)");
        System.out.println("  --skip-check            跳过数据规模预检");
        System.out.println("  --help                  显示本帮助");
        System.out.println();
        System.out.println("示例：");
        System.out.println("  ./run_abac_bench.sh --explain --iterations=200");
        System.out.println("  ./run_abac_bench.sh --pool-size=1000 --scope-mode=large");
    }

    // ------------------------------------------------------------------
    // 主流程
    // ------------------------------------------------------------------
    private void run() throws Exception {
        Class.forName("org.postgresql.Driver");
        buildScopeKeys();

        System.out.println("=== ABAC 数据范围过滤压测 ===");
        System.out.println("目标 SQL : EXISTS semi-join on ss_sys_abac_scope");
        System.out.println("JDBC URL : " + url);
        System.out.println("并发配置 : " + threads + " 虚拟用户 / " + poolSize + " 连接 / "
                + iterations + " 次每用户 / " + warmup + " 次预热");
        System.out.println("授权范围 : " + scopeMode + " / 每次返回 " + limit + " 行");
        System.out.println();

        pool = new ConnectionPool(url, user, password, poolSize);
        pool.init();
        try {
            if (!skipCheck) {
                preflight();
            }
            if (explain) {
                printExplain();
            }
            execute();
        } finally {
            pool.closeAll();
        }
    }

    /** 与求值器一致：scope_key = md5(join(sorted(distinct(roleIds)), ","))，单角色即 md5(roleId)。 */
    private void buildScopeKeys() throws Exception {
        scopeKeys = new String[1001];
        for (int i = 1; i <= 1000; i++) {
            scopeKeys[i] = md5Hex("bench_role_" + pad4(i));
        }
    }

    private static String md5Hex(String value) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("MD5");
        byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(32);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    private static String pad4(int value) {
        String text = Integer.toString(value);
        StringBuilder sb = new StringBuilder(4);
        for (int i = text.length(); i < 4; i++) {
            sb.append('0');
        }
        return sb.append(text).toString();
    }

    private void preflight() throws SQLException, InterruptedException {
        Connection conn = pool.borrow();
        try {
            Statement st = conn.createStatement();
            try {
                ResultSet rs = st.executeQuery(
                        "SELECT (SELECT count(*) FROM st_stbprp_b WHERE stcd LIKE 'BCH%' AND length(stcd)=9), "
                                + "(SELECT count(*) FROM ss_sys_abac_scope_binding WHERE role_ids LIKE 'bench_role_%'), "
                                + "(SELECT count(*) FROM ss_sys_abac_scope)");
                if (!rs.next()) {
                    throw new SQLException("数据预检未返回结果");
                }
                long stations = rs.getLong(1);
                long scopes = rs.getLong(2);
                long materialized = rs.getLong(3);
                System.out.printf("数据预检 : 测站 %,d / 作用域 %,d / 物化行 %,d%n",
                        stations, scopes, materialized);
                if (stations == 0 || scopes == 0 || materialized == 0) {
                    System.out.println("警告：未发现压测数据，请先执行 abac_bench_seed.sql（或用 --skip-check 跳过）");
                }
            } finally {
                st.close();
            }
        } finally {
            pool.release(conn);
        }
    }

    private void printExplain() throws SQLException, InterruptedException {
        Connection conn = pool.borrow();
        try {
            int[] samples = new int[]{1, 950, 995}; // 小 / 中 / 大
            String[] labels = new String[]{"小范围(1千站)", "中范围(1万站)", "大范围(10万站)"};
            for (int i = 0; i < samples.length; i++) {
                PreparedStatement ps = conn.prepareStatement("EXPLAIN (ANALYZE, BUFFERS) " + SCOPE_SQL);
                try {
                    ps.setString(1, scopeKeys[samples[i]]);
                    ps.setInt(2, limit);
                    ResultSet rs = ps.executeQuery();
                    System.out.println("--- EXPLAIN " + labels[i] + " ---");
                    while (rs.next()) {
                        System.out.println(rs.getString(1));
                    }
                    System.out.println();
                } finally {
                    ps.close();
                }
            }
        } finally {
            pool.release(conn);
        }
    }

    private void execute() throws InterruptedException {
        final CountDownLatch start = new CountDownLatch(1);
        final CountDownLatch done = new CountDownLatch(threads);
        final AtomicInteger success = new AtomicInteger();
        final AtomicInteger failure = new AtomicInteger();
        final long[][] latencies = new long[threads][];
        final Worker[] workers = new Worker[threads];

        long beginNanos = System.nanoTime();
        for (int i = 0; i < threads; i++) {
            workers[i] = new Worker(i, start, done, success, failure, latencies);
            Thread thread = new Thread(workers[i], "abac-bench-" + i);
            thread.setDaemon(true);
            thread.start();
        }

        System.out.println("压测开始，等待全部 " + threads + " 个线程就绪并同时发起查询...");
        start.countDown();
        done.await();
        long elapsedNanos = System.nanoTime() - beginNanos;

        // 汇总延迟（排除失败请求）
        int totalSamples = success.get();
        long[] all = new long[totalSamples];
        int pos = 0;
        for (int i = 0; i < threads; i++) {
            long[] local = latencies[i];
            if (local == null) {
                continue;
            }
            for (int j = 0; j < local.length; j++) {
                if (local[j] >= 0) {
                    all[pos++] = local[j];
                }
            }
        }
        if (pos < totalSamples) {
            all = Arrays.copyOf(all, pos);
        }
        Arrays.sort(all);

        double elapsedSeconds = elapsedNanos / 1_000_000_000.0;
        double qps = elapsedSeconds > 0 ? totalSamples / elapsedSeconds : 0;

        System.out.println();
        System.out.println("=== 压测结果 ===");
        System.out.printf("总请求   : %,d （成功 %,d / 失败 %,d）%n",
                (long) threads * iterations, success.get(), failure.get());
        System.out.printf("总耗时   : %.2f s%n", elapsedSeconds);
        System.out.printf("QPS      : %.0f%n", qps);
        if (all.length > 0) {
            System.out.printf("延迟(ms) : P50=%.2f  P90=%.2f  P95=%.2f  P99=%.2f  MAX=%.2f%n",
                    percentile(all, 0.50), percentile(all, 0.90),
                    percentile(all, 0.95), percentile(all, 0.99),
                    all[all.length - 1] / 1_000_000.0);
        }
        System.out.println("说明     : 延迟为客户端观测值（含网络与结果集消费），"
                + "P99 用于判断长尾是否可接受。");
    }

    private static double percentile(long[] sorted, double ratio) {
        if (sorted.length == 0) {
            return 0;
        }
        int index = Math.min(sorted.length - 1, (int) Math.ceil(sorted.length * ratio) - 1);
        return sorted[Math.max(0, index)] / 1_000_000.0;
    }

    private int pickScope() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if ("small".equals(scopeMode)) {
            return 1 + random.nextInt(900);
        }
        if ("medium".equals(scopeMode)) {
            return 901 + random.nextInt(90);
        }
        if ("large".equals(scopeMode)) {
            return 991 + random.nextInt(10);
        }
        return 1 + random.nextInt(1000);
    }

    // ------------------------------------------------------------------
    // 工作线程
    // ------------------------------------------------------------------
    private final class Worker implements Runnable {
        private final int index;
        private final CountDownLatch start;
        private final CountDownLatch done;
        private final AtomicInteger success;
        private final AtomicInteger failure;
        private final long[][] latencies;

        Worker(int index, CountDownLatch start, CountDownLatch done,
               AtomicInteger success, AtomicInteger failure, long[][] latencies) {
            this.index = index;
            this.start = start;
            this.done = done;
            this.success = success;
            this.failure = failure;
            this.latencies = latencies;
        }

        @Override
        public void run() {
            Connection conn = null;
            try {
                start.await();
                conn = pool.borrow();
                PreparedStatement ps = conn.prepareStatement(SCOPE_SQL);
                ps.setQueryTimeout(timeoutSeconds);
                ps.setInt(2, limit);
                try {
                    for (int i = 0; i < warmup; i++) {
                        queryOnce(ps, scopeKeys[pickScope()]);
                    }
                    long[] local = new long[iterations];
                    for (int i = 0; i < iterations; i++) {
                        String key = scopeKeys[pickScope()];
                        long t0 = System.nanoTime();
                        boolean ok = false;
                        try {
                            queryOnce(ps, key);
                            ok = true;
                        } catch (SQLException e) {
                            failure.incrementAndGet();
                        }
                        local[i] = ok ? (System.nanoTime() - t0) / 1_000_000L : -1L;
                        if (ok) {
                            success.incrementAndGet();
                        }
                    }
                    latencies[index] = local;
                } finally {
                    ps.close();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                failure.incrementAndGet();
                System.err.println("线程 " + index + " 异常：" + e.getMessage());
            } finally {
                if (conn != null) {
                    pool.release(conn);
                }
                done.countDown();
            }
        }

        private void queryOnce(PreparedStatement ps, String key) throws SQLException {
            ps.setString(1, key);
            ResultSet rs = ps.executeQuery();
            try {
                while (rs.next()) {
                    // 完整消费结果集，确保网络传输成本计入延迟
                    rs.getString(1);
                    rs.getString(2);
                }
            } finally {
                rs.close();
            }
        }
    }

    // ------------------------------------------------------------------
    // 简易数据库连接池
    // ------------------------------------------------------------------
    private static final class ConnectionPool {
        private final String url;
        private final String user;
        private final String password;
        private final BlockingQueue<Connection> queue;

        ConnectionPool(String url, String user, String password, int size) {
            this.url = url;
            this.user = user;
            this.password = password;
            this.queue = new ArrayBlockingQueue<Connection>(size);
        }

        void init() throws SQLException {
            for (int i = 0; i < queue.remainingCapacity(); i++) {
                Connection conn = DriverManager.getConnection(url, user, password);
                conn.setAutoCommit(true);
                queue.add(conn);
            }
            System.out.println("连接池就绪 : " + queue.size() + " 个连接");
        }

        Connection borrow() throws InterruptedException {
            return queue.take();
        }

        void release(Connection conn) {
            if (conn != null) {
                queue.offer(conn);
            }
        }

        void closeAll() {
            Connection conn;
            while ((conn = queue.poll()) != null) {
                try {
                    conn.close();
                } catch (SQLException ignored) {
                    // 关闭阶段忽略异常
                }
            }
        }
    }
}

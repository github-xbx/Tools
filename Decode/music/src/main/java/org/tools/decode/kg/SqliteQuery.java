package org.tools.decode.kg;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SQLite JDBC 查询工具类。
 *
 * <p>替代 {@code KggV5Decoder.queryKeys()} 中调用外部 {@code sqlite3.exe} 子进程的做法，
 * 直接通过 {@code org.xerial:sqlite-jdbc} 驱动在进程内查询，省去外部二进制依赖。</p>
 *
 * <p>使用前需在 {@code pom.xml} 中加入依赖：</p>
 * <pre>{@code
 * <dependency>
 *     <groupId>org.xerial</groupId>
 *     <artifactId>sqlite-jdbc</artifactId>
 *     <version>3.45.1.0</version>
 * </dependency>
 * }</pre>
 *
 * <p>本类为无状态工具类，线程安全，不可实例化。</p>
 */
final class SqliteQuery {

    private SqliteQuery() {
    }

    /**
     * 打开数据库只读连接。
     *
     * <p>附加 {@code mode=ro}（只读）与 {@code open_mode=1}（只读打开），
     * 避免对数据库产生任何写入或创建缺失文件的行为。</p>
     *
     * @param database 数据库文件路径（可为临时解密出的明文库）
     * @return 只读连接
     * @throws IOException 驱动缺失或连接失败
     */
    private static Connection openReadOnly(Path database) throws IOException {
        String url = "jdbc:sqlite:file:" + database.toAbsolutePath() + "?mode=ro&open_mode=1";
        try {
            return DriverManager.getConnection(url);
        } catch (SQLException e) {
            throw new IOException("无法打开 SQLite 数据库: " + database, e);
        }
    }

    /**
     * 执行无参数查询，返回所有行。列名 -> 值（值为 {@code null} 时返回 {@code null}）。
     *
     * @param database 数据库文件路径
     * @param sql      查询语句（不应含用户可控输入）
     * @return 结果集，每行是一个有序的 {@code Map}
     * @throws IOException 连接或查询失败
     */
    static List<Map<String, String>> query(Path database, String sql) throws IOException {
        try (Connection connection = openReadOnly(database);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            ResultSetMetaData meta = result.getMetaData();
            int columns = meta.getColumnCount();
            List<String> labels = new ArrayList<>(columns);
            for (int i = 1; i <= columns; i++) {
                labels.add(meta.getColumnLabel(i));
            }
            List<Map<String, String>> rows = new ArrayList<>();
            while (result.next()) {
                Map<String, String> row = new LinkedHashMap<>();
                for (String label : labels) {
                    row.put(label, result.getString(label));
                }
                rows.add(row);
            }
            return rows;
        } catch (SQLException e) {
            throw new IOException("SQLite 查询失败: " + sql, e);
        }
    }

    /**
     * 查询单表两列映射，第一列作为键、第二列作为值（跳过任一列为 {@code null} 或空白的行）。
     *
     * <p>等价于原 {@code queryKeys()} 的 {@code hash -> key} 语义，可直接替换其子进程实现。</p>
     *
     * @param database 数据库文件路径
     * @param sql      需返回恰好两列的查询语句
     * @return 键值映射，保持查询顺序
     * @throws IOException 连接、查询失败或结果列数不足两列
     */
    static Map<String, String> queryPairs(Path database, String sql) throws IOException {
        List<Map<String, String>> rows = query(database, sql);
        Map<String, String> mapping = new LinkedHashMap<>();
        for (Map<String, String> row : rows) {
            if (row.size() < 2) {
                throw new IOException("查询结果列数不足两列，无法构建键值映射: " + sql);
            }
            List<String> values = new ArrayList<>(row.values());
            String key = values.get(0);
            String value = values.get(1);
            if (key == null || key.isBlank() || value == null || value.isBlank()) {
                continue;
            }
            mapping.put(key, value);
        }
        return mapping;
    }

    /**
     * 快速返回第一行第一列的字符串值，无结果时返回 {@code null}。
     *
     * @param database 数据库文件路径
     * @param sql      查询语句
     * @return 首个标量值或 {@code null}
     * @throws IOException 连接或查询失败
     */
    static String queryScalar(Path database, String sql) throws IOException {
        List<Map<String, String>> rows = query(database, sql);
        if (rows.isEmpty()) {
            return null;
        }
        return rows.get(0).values().iterator().next();
    }
}

package org.example.ecmo.utils;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 批量构建 SQL 语句工具类
 */
public class BatchSqlBuilder {

    // 表名和列名允许的字符：字母、数字、下划线（不可数字开头）
    private static final Pattern IDENTIFIER_PATTERN = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_]*$");

    /**
     * 校验标识符（表名或列名）是否安全，防止 SQL 注入
     */
    private static void validateIdentifier(String name, String type) {
        if (name == null || !IDENTIFIER_PATTERN.matcher(name).matches()) {
            throw new IllegalArgumentException(
                    String.format("非法的 %s: %s (只允许字母、数字、下划线，且不能以数字开头)", type, name)
            );
        }
    }

    /**
     * 构建批量 INSERT 语句
     *
     * @param tableName 目标表名
     * @param columns   有序的数据库列名列表
     * @param batchSize 本批次的数据行数
     * @return INSERT SQL 字符串，每行占位符为 (?, ?, ...)
     */
    public static String buildBatchInsertSql(String tableName, List<String> columns, int batchSize) {
        // 校验表名
        validateIdentifier(tableName, "表名");

        // 校验列名
        for (String column : columns) {
            validateIdentifier(column, "列名");
        }

        // 构建列名串：col1, col2, ...
        String columnStr = String.join(", ", columns);

        // 单行占位符：(?, ?, ...)
        String rowPlaceholder = "(" + columns.stream().map(c -> "?").collect(Collectors.joining(", ")) + ")";

        // 多行占位符： (?, ?, ...), (?, ?, ...), ...
        String valuePlaceholders = IntStream.range(0, batchSize)
                .mapToObj(i -> rowPlaceholder)
                .collect(Collectors.joining(", "));

        return String.format("INSERT INTO %s (%s) VALUES %s", tableName, columnStr, valuePlaceholders);
    }

    /**
     * 将数据行列表转换为批量参数数组（每行是一个 Object[]，顺序与 columns 对应）
     *
     * @param dataList      数据行列表，每行是 Map<数据库列名, 值>
     * @param orderedColumns 有序的列名列表（必须与 buildBatchInsertSql 的 columns 顺序一致）
     * @return 批量参数列表 List<Object[]>
     */
    public static List<Object[]> buildBatchArgs(List<Map<String, String>> dataList, List<String> orderedColumns) {
        return buildBatchArgs(dataList, orderedColumns, orderedColumns.size());
    }

    /**
     * 将数据行列表转换为批量参数数组（每行是一个 Object[]，顺序与 columns 对应）
     *
     * @param dataList           数据行列表，每行是 Map<数据库列名, 值>
     * @param orderedColumns     有序的列名列表（必须与 buildBatchInsertSql 的 columns 顺序一致）
     * @param expectedColumnCount 期望的列数（用于防御性检查）
     * @return 批量参数列表 List<Object[]>
     */
    public static List<Object[]> buildBatchArgs(List<Map<String, String>> dataList, List<String> orderedColumns, int expectedColumnCount) {
        List<Object[]> batchArgs = new ArrayList<>(dataList.size());
        // 使用期望的列数，确保与 SQL 中的占位符数量一致
        int columnCount = expectedColumnCount;
        
        for (Map<String, String> row : dataList) {
            Object[] rowArgs = new Object[columnCount];
            for (int i = 0; i < columnCount; i++) {
                // 如果索引超出 orderedColumns 的范围，使用 null
                if (i < orderedColumns.size()) {
                    String columnName = orderedColumns.get(i);
                    rowArgs[i] = row.get(columnName);
                } else {
                    rowArgs[i] = null;
                }
            }
            batchArgs.add(rowArgs);
        }
        return batchArgs;
    }
}
package org.example.ecmo.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.ecmo.entity.Task;
import org.example.ecmo.entity.TaskStatus;
import org.example.ecmo.mapper.TaskMapper;
import org.example.ecmo.service.TaskExecutorService;
import org.example.ecmo.utils.BatchSqlBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskExecutorServiceImpl implements TaskExecutorService {

    private final TaskMapper taskMapper;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void executeImport(Long taskId) {
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            log.error("任务不存在：{}", taskId);
            return;
        }

        String taskName = task.getName();
        log.info("任务开始执行：{}", taskName);
        appendLog(taskId, "任务开始执行");

        try {
            Map<String, Object> config = task.getImportConfig();
            String filePath = (String) config.get("filePath");
            String tableName = (String) config.get("tableName");
            Object rawMappings = task.getFieldMappings();

            List<Map<String, String>> excelData = readExcel(filePath, rawMappings);
            if (excelData.isEmpty()) {
                task.setStatus(TaskStatus.COMPLETED);
                task.setProgress(100);
                task.setCompletedAt(LocalDateTime.now());
                taskMapper.updateById(task);
                appendLog(taskId, "Excel 无有效数据，导入完成");
                return;
            }

            task.setTotalCount(excelData.size());
            task.setProgress(0);
            taskMapper.updateById(task);

            int successCount = batchInsert(tableName, parseFieldMappings(rawMappings), excelData, task);

            task.setProgress(100);
            task.setSuccessCount(successCount);
            task.setFailCount(excelData.size() - successCount);
            task.setStatus(TaskStatus.COMPLETED);
            task.setCompletedAt(LocalDateTime.now());
            taskMapper.updateById(task);

            appendLog(taskId, String.format("导入完成，成功 %d 条，失败 %d 条", successCount, excelData.size() - successCount));

        } catch (Exception e) {
            log.error("任务执行失败，taskId={}", taskId, e);
            task.setStatus(TaskStatus.ERROR);
            task.setErrorMessage(e.getMessage());
            task.setUpdatedAt(LocalDateTime.now());

            int retryCount = task.getRetryCount() != null ? task.getRetryCount() + 1 : 1;
            task.setRetryCount(retryCount);
            if (retryCount <= 3) {
                task.setNextRetryAt(LocalDateTime.now().plusMinutes((long) Math.pow(2, retryCount)));
            } else {
                task.setNextRetryAt(null);
            }
            taskMapper.updateById(task);
            appendLog(taskId, "任务执行失败：" + e.getMessage());
        }
    }

    public void appendLog(Long taskId, String content) {
        if (taskId == null || !StringUtils.hasText(content)) {
            return;
        }
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            log.warn("追加日志失败：任务不存在，taskId={}", taskId);
            return;
        }

        List<Map<String, Object>> logs = task.getLogs();
        if (logs == null) {
            logs = new ArrayList<>();
        }
        Map<String, Object> logEntry = new HashMap<>();
        logEntry.put("timestamp", LocalDateTime.now().toString());
        logEntry.put("content", content);
        logs.add(logEntry);

        task.setLogs(logs);
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
    }

    public List<Map<String, String>> readExcel(String filePath, Object fieldMappings) {
        List<FieldMapping> mappings = parseFieldMappings(fieldMappings);
        if (mappings.isEmpty()) {
            log.warn("字段映射为空，无法读取Excel");
            return Collections.emptyList();
        }

        Map<Integer, String> headerIndexMap = new HashMap<>();
        EasyExcel.read(filePath, new AnalysisEventListener<Map<Integer, String>>() {
            @Override
            public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
                headMap.forEach(headerIndexMap::put);
            }

            @Override
            public void invoke(Map<Integer, String> data, AnalysisContext context) {
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
            }
        }).sheet().doRead();

        if (headerIndexMap.isEmpty()) {
            log.error("读取表头失败，文件: {}", filePath);
            return Collections.emptyList();
        }
        log.info(headerIndexMap.toString());
        Set<String> requiredFields = new HashSet<>();
        for (FieldMapping mapping : mappings) {
            requiredFields.add(mapping.getTableField());
        }
        requiredFields.add("updated_at");

        Map<Integer, String> indexToDbField = new HashMap<>();
        for (Map.Entry<Integer, String> entry : headerIndexMap.entrySet()) {
            String excelHeader = entry.getValue().trim();
            for (FieldMapping mapping : mappings) {
                if (mapping.getExcelField().equalsIgnoreCase(excelHeader)) {
                    indexToDbField.put(entry.getKey(), mapping.getTableField());
                    break;
                }
            }
        }

        List<Map<String, String>> resultList = new ArrayList<>();
        EasyExcel.read(filePath, new AnalysisEventListener<Map<Integer, String>>() {
            private boolean isFirstRow = true;
            @Override
            public void invoke(Map<Integer, String> rowData, AnalysisContext context) {
                // 跳过第一行（表头）
                if (isFirstRow) {
                    isFirstRow = false;
                    return;
                }
                if (rowData.isEmpty()) return;
                Map<String, String> dbRow = new HashMap<>();

                for (String field : requiredFields) {
                    dbRow.put(field, null);
                }

                rowData.forEach((index, value) -> {
                    String dbField = indexToDbField.get(index);
                    if (dbField != null) {
                        dbRow.put(dbField, value);
                    }
                });

                resultList.add(dbRow);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
            }
        }).sheet().doRead();

        return resultList;
    }

    private int batchInsert(String tableName, List<FieldMapping> mappings,
                            List<Map<String, String>> data, Task task) {
        if (data == null || data.isEmpty()) return 0;

        List<String> orderedColumns = new ArrayList<>();
        if (mappings != null && !mappings.isEmpty()) {
            for (FieldMapping mapping : mappings) {
                String dbField = mapping.getTableField();
                if (dbField != null && !dbField.isEmpty()) {
                    orderedColumns.add(dbField);
                }
            }
        }

        if (orderedColumns.isEmpty()) {
            throw new IllegalArgumentException("字段映射为空，无法构建插入列");
        }

        if (!orderedColumns.contains("updated_at")) {
            orderedColumns.add("updated_at");
        }

        final int BATCH_SIZE = 200;
        int totalSuccess = 0;
        int totalRows = data.size();
        final int columnCount = orderedColumns.size();
        LocalDateTime now = LocalDateTime.now();

        log.info("批量插入开始，表名: {}, 列数: {}, 总行数: {}", tableName, columnCount, totalRows);


        for (int i = 0; i < totalRows; i += BATCH_SIZE) {
            int end = Math.min(i + BATCH_SIZE, totalRows);
            List<Map<String, String>> batch = data.subList(i, end);

            if (batch == null || batch.isEmpty()) {
                log.warn("批次为空，跳过");
                continue;
            }

            if (orderedColumns.size() != columnCount) {
                log.error("列数在循环中发生变化！期望: {}, 实际: {}", columnCount, orderedColumns.size());
                throw new IllegalStateException("列数在循环中发生变化");
            }

            // 将当前批次的行转换为参数数组
            List<Object[]> batchArgs = new ArrayList<>(batch.size());
            for (Map<String, String> row : batch) {
                Object[] rowArgs = new Object[orderedColumns.size()];
                for (int j = 0; j < orderedColumns.size(); j++) {
                    String col = orderedColumns.get(j);
                    if ("updated_at".equals(col)) {
                        rowArgs[j] = now.toString(); // 根据需要设置时间
                    } else {
                        rowArgs[j] = row.getOrDefault(col, null);
                    }
                }
                batchArgs.add(rowArgs);
            }
            String sql = "INSERT INTO " + tableName + " (" +
                    String.join(", ", orderedColumns) + ") VALUES (" +
                    String.join(", ", Collections.nCopies(orderedColumns.size(), "?")) + ")";

            // 执行批量（此时每个 Object[] 正好对应一行，占位符数量匹配）
            int[] results = jdbcTemplate.batchUpdate(sql, batchArgs);
            int batchSuccess = Arrays.stream(results).sum();
            totalSuccess += batchSuccess;

            log.info("构建的 SQL: {}", sql);
            log.info("参数数量: {}, 每行参数数: {}", batchArgs.size(), batchArgs.isEmpty() ? 0 : batchArgs.get(0).length);


            if (task != null) {
                int progress = (int) (((double) (i + batch.size()) / totalRows) * 100);
                task.setProgress(Math.min(progress, 100));
                task.setSuccessCount(totalSuccess);
                task.setUpdatedAt(LocalDateTime.now());
                taskMapper.updateById(task);
            }
        }
        return totalSuccess;
    }

    private List<FieldMapping> parseFieldMappings(Object fieldMappings) {
        if (fieldMappings == null) {
            return Collections.emptyList();
        }

        if (fieldMappings instanceof List) {
            List<?> list = (List<?>) fieldMappings;
            return list.stream()
                    .filter(item -> item instanceof Map)
                    .map(item -> {
                        Map<?, ?> map = (Map<?, ?>) item;
                        String excelField = Objects.toString(map.get("excelField"), "");
                        String tableField = Objects.toString(map.get("tableField"), "");
                        return new FieldMapping(excelField, tableField);
                    })
                    .filter(m -> !m.getExcelField().isEmpty() && !m.getTableField().isEmpty())
                    .collect(Collectors.toList());
        }

        if (fieldMappings instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) fieldMappings;
            return map.entrySet().stream()
                    .map(entry -> new FieldMapping(
                            Objects.toString(entry.getKey(), ""),
                            Objects.toString(entry.getValue(), "")))
                    .collect(Collectors.toList());
        }

        log.error("不支持的 fieldMappings 类型: {}", fieldMappings.getClass());
        return Collections.emptyList();
    }

    private static class FieldMapping {
        private final String excelField;
        private final String tableField;

        FieldMapping(String excelField, String tableField) {
            this.excelField = excelField;
            this.tableField = tableField;
        }

        public String getExcelField() {
            return excelField;
        }

        public String getTableField() {
            return tableField;
        }
    }
}
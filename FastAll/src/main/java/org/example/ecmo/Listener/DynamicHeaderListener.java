package org.example.ecmo.Listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.metadata.data.ReadCellData;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Slf4j
@Getter
public class DynamicHeaderListener extends AnalysisEventListener<Map<Integer,String>> {
    // 存储表头映射：列索引 -> 列名
    private final Map<Integer, String> columnMap = new HashMap<>();
    // 用来存放表头字符串的列表
    private final List<String> headerList = new ArrayList<>();
    // 数据行列表，每行是一个 Map<String, String>（列名 -> 单元格值）
    @Getter
    private final List<Map<String, String>> dataList = new ArrayList<>();
    // 1. 捕获表头
    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        headerList.addAll(headMap.values());
        System.out.println("表头列表：" + headerList);
    }

    // 2. 处理数据行
    @Override
    public void invoke(Map<Integer, String> rowData, AnalysisContext context) {
        // 将行数据从索引映射转换为列名映射
        Map<String, String> row = new HashMap<>();
        for (Map.Entry<Integer, String> entry : rowData.entrySet()) {
            int index = entry.getKey();
            String value = entry.getValue();
            // 根据索引获取列名，如果索引超出表头范围则用占位符
            String columnName = index < headerList.size() ? headerList.get(index) : "列_" + index;
            row.put(columnName, value);
        }
        dataList.add(row);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
    }

    // 提供一个 getter 让外部获取表头列表
    public List<String> getHeaderList() {
        return headerList;
    }
}

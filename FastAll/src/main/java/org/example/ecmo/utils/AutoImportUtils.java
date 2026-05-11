package org.example.ecmo.utils;

import cn.hutool.core.text.AntPathMatcher;
import com.alibaba.excel.EasyExcel;
import org.example.ecmo.Listener.DynamicHeaderListener;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Component
public class AutoImportUtils {
    private final AntPathMatcher matcher = new AntPathMatcher();
    /***
     * 获取指定目录下的文件列表
     */
    public List<String> getFiles(String path,List<String> whitelist){
        File dir = new File(path);
        if(!dir.exists()) dir.mkdirs();
        File[] files = dir.listFiles((d,name)->{
            if(whitelist == null || whitelist.isEmpty())
                return true;
            for (String pattern:whitelist)
            {
                if (matcher.match(pattern, name)) {
                    return true;
                }
            }
            return false;
        });
        return files != null
                ? Arrays.stream(files).map(File::getAbsolutePath).collect(Collectors.toList())
                : Collections.emptyList();
    }
    /**
     * 根据excel文件路径获取文件表头
     * */
    public List<String> getHead(String path) {
        if(path==null||path.isEmpty())return null;
        DynamicHeaderListener Listener = new DynamicHeaderListener();
        System.out.println(path);
        EasyExcel.read(path,Listener).sheet().doRead();
        return Listener.getHeaderList();
    }
    /**
     * 根据excel文件路径获取数据行
     * */
    public List<Map<String, String>> getData(String path)
    {
        DynamicHeaderListener listener = new DynamicHeaderListener();
        EasyExcel.read(path,listener).sheet().doRead();
        return listener.getDataList();
    }

    /**
     *  构建sql插入语句
     * */

}

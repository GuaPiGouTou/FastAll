package org.example.ecmo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.ecmo.entity.Task;
@Mapper
public interface TaskMapper extends BaseMapper<Task> {

}

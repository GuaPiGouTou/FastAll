package org.example.ecmo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.ecmo.entity.SysAppGroup;
import org.example.ecmo.mapper.SysAppGroupMapper;
import org.example.ecmo.service.SysAppGroupService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysAppGroupServiceImpl extends ServiceImpl<SysAppGroupMapper, SysAppGroup> implements SysAppGroupService {
    @Override
    public void saveBatch(List<SysAppGroup> appGroups) {
        super.saveBatch(appGroups);
    }
}

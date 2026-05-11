package org.example.ecmo.service;

import org.example.ecmo.entity.SysAppGroup;

import java.util.List;

public interface SysAppGroupService {
    void saveBatch(List<SysAppGroup> appGroups);
}

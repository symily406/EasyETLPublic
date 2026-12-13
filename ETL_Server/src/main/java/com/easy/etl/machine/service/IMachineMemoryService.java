package com.easy.etl.machine.service;

import java.util.List;

import com.easy.etl.machine.entity.MachineMemory;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * 服务器内存-服务类
 * @author 邵勇
 * @time 2024-01-17
 */
public interface  IMachineMemoryService extends IBaseService<MachineMemory> {

	public boolean saveOrUpdateMachineMemory(MachineMemory machineMemory);

}


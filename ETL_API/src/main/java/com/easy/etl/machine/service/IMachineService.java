package com.easy.etl.machine.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.machine.dto.MachineDTO;
import com.easy.etl.machine.entity.Machine;
import com.easy.etl.machine.model.MachineInfo;
import com.easy.etl.machine.vo.MachineVo;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

import java.util.List;

/**
 * 服务器-服务类
 *
 * @author 邵勇
 * @time 2024-01-17
 */
public interface IMachineService extends IBaseService<Machine> {

    public void deleteMachineById(String machineId);

    public boolean saveOrUpdateMachine(MachineInfo machineInfo);

    IPage<MachineVo> queryMachinePage(IPage<MachineVo> page, MachineDTO param);

    List<MachineVo> queryMachineAll(MachineDTO param);

    public MachineVo queryMachineByCondition(MachineDTO param);
    
}


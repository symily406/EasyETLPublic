package com.easy.run.tenant;

import com.easy.etl.backup.entity.ProjectTaskEvnBackup;
import com.easy.etl.conf.entity.*;
import com.easy.etl.dbSource.entity.DbSource;
import com.easy.etl.dbSource.entity.DbSourceTable;
import com.easy.etl.dbSource.entity.DbSourceTableColumn;
import com.easy.etl.dbSourceDatax.entity.DbSourceDatax;
import com.easy.etl.dbSourceType.entity.DbSourceType;
import com.easy.etl.execute.entity.ExecuteJob;
import com.easy.etl.fieldTypeDict.entity.DbFieldTypeDict;
import com.easy.etl.flowRunJob.entity.FlowRunJob;
import com.easy.etl.flowRunJob.entity.FlowRunJobNode;
import com.easy.etl.flowRunJob.entity.FlowRunJobPnode;
import com.easy.etl.machine.entity.*;
import com.easy.etl.projectDbSource.entity.ProjectDbSource;
import com.easy.etl.projectTask.entity.ProjectTaskLazy;
import com.easy.etl.projectTaskEvn.entity.ProjectTaskEvn;
import com.easy.etl.projectTaskFlow.entity.*;
import com.easy.etl.runTaskJob.entity.*;
import com.easy.etl.taskJob.entity.TaskJob;
import com.easy.etl.taskJob.entity.TaskJobRelyOn;
import com.easy.system.area.entity.Area;
import com.easy.system.company.entity.Company;
import com.easy.system.company.entity.CompanyFunction;
import com.easy.system.dict.entity.DictValues;
import com.easy.system.menu.entity.Menu;
import com.easy.system.menu.entity.MenuRole;
import com.easy.system.role.entity.Role;
import com.easy.system.role.entity.RoleDataPermission;
import com.easy.system.role.entity.RoleFunction;
import com.easy.system.staff.entity.StaffDuty;
import com.easy.system.staff.entity.StaffInfo;
import com.easy.system.staff.entity.StaffRole;
import com.easy.system.taskSchedule.entity.TaskScheduleLog;
import com.spring.boot.tenant.table.IgnoreTablesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class IgnoreTablesConfiguration {
	@Bean
	public IgnoreTablesCustomizer ignoreTablesCustomizer() {
		return rule -> {
			rule.addTableName("TASK");
			rule.addTableName("FAIL_TASK");
			rule.addTableName("DBSOURCE");
			rule.addTableName("X");
			rule.addTableName("A");
			rule.addTableName("B");
			rule.addTableName("C");
			rule.addTableName(RoleFunction.class);
			rule.addTableName(StaffRole.class);
			rule.addTableName(MenuRole.class);
			rule.addTableName(Menu.class);
			rule.addTableName(CompanyFunction.class);
			rule.addTableName(Company.class);
			rule.addTableName(Role.class);
			rule.addTableName(Area.class);
			rule.addTableName(StaffInfo.class);
			rule.addTableName(DictValues.class);
			rule.addTableName(RoleDataPermission.class);
			rule.addTableName(StaffDuty.class);
			rule.addTableName(MachineCpu.class);
			rule.addTableName(RunTaskJobDirtyRecord.class);
			rule.addTableName(TaskScheduleLog.class);
			rule.addTableName(RunTaskJobLazy.class);
			rule.addTableName(RunTaskJobLog.class);
			rule.addTableName(RunTaskJobTime.class);
			rule.addTableName(FlowJobContent.class);
			rule.addTableName(FlowJobParameter.class);
			rule.addTableName(FlowJobNode.class);
			rule.addTableName(FlowJobPnode.class);
			rule.addTableName(FlowRunJobContent.class);
			rule.addTableName(FlowRunJobNode.class);
			rule.addTableName(FlowRunJobPnode.class);
			rule.addTableName(TaskJobRelyOn.class);
			rule.addTableName(ExecuteJob.class);
			rule.addTableName(DbFieldTypeDict.class);
			rule.addTableName(DbSourceDatax.class);
			rule.addTableName(Machine.class);
			rule.addTableName(MachineJvm.class);
			rule.addTableName(MachineMemory.class);
			rule.addTableName(MachineHardDisk.class);
			rule.addTableName(RunTaskJob.class);
			rule.addTableName(DbSourceTable.class);
			rule.addTableName(DbSourceTableColumn.class);
			rule.addTableName(ProjectTaskLazy.class);
		};
	}
}


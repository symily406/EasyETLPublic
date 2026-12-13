package  com.easy.system.operationLog.dto;

import java.util.List;

import com.spring.boot.ext.kit.StrKit;
import com.easy.system.operationLog.entity.OperationLog;

/**
*  操作日志-数据传输对象实体类
 * @author 
 * @time 
 */
public class OperationLogDTO extends OperationLog{

	private static final long serialVersionUID = -2218951503272163901L;
	
	private List<Integer> logTypes;
	
	private String staffName;
	
	private String startDate;
	
	private String endDate;
	
	public String getStaffName() {
		return staffName;
	}

	public void setStaffName(String staffName) {
		this.staffName = staffName;
	}

	public String getStartDate() {
		return startDate;
	}

	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}

	public String getEndDate() {
		return endDate;
	}

	public void setEndDate(String endDate) {
		this.endDate = endDate;
	}

	public List<Integer> getLogTypes() {
		return logTypes;
	}

	public void setLogTypes(List<Integer> logTypes) {
		this.logTypes = logTypes;
	}

}


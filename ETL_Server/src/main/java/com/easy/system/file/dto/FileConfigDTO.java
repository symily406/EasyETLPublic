package  com.easy.system.file.dto;

import java.util.List;

import com.easy.system.file.entity.FileConfig;

/**
*  文件上传配置-数据传输对象实体类
 * @author 
 * @time 
 */
public class FileConfigDTO extends FileConfig{

	private static final long serialVersionUID = -8465697295544830929L;

	private List<String> queryFileTypes;

	public List<String> getQueryFileTypes() {
		return queryFileTypes;
	}

	public void setQueryFileTypes(List<String> queryFileTypes) {
		this.queryFileTypes = queryFileTypes;
	}
}


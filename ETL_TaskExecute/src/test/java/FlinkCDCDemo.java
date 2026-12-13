import cn.hutool.core.io.FileUtil;
import com.easy.etl.common.db.kit.DbKit;
//import com.easy.etl.flink.FlinkCDC;
import com.spring.boot.ext.kit.DataMap;
import com.spring.boot.ext.kit.jackson.JsonKit;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;

public class FlinkCDCDemo {
    public static void main(String[] args) throws Exception {
//        String content = FileUtil.readUtf8String("D:\\IdeaWorks\\BigDataETL\\EasyETL\\flinkcdc\\syc.sql");
//        try(FlinkCDC flinkCDC=new FlinkCDC("jdbc:hive2://node01:10009", "root", "")){
//            flinkCDC.executeQuery("STOP JOB '575759e618724640d5bedfd62bb9ed2c' WITH SAVEPOINT;");

//            List<String> list = Arrays.asList(StringUtils.split(content, ";"));
//            for (String sql : list) {
//                sql = StringUtils.trim(DbKit.removeComments(sql));
//                if (StringUtils.isEmpty(sql)) {
//                    continue;
//                }
//                System.out.println(sql);
//                List<DataMap> list1= flinkCDC.executeQuery(sql);
//                System.out.println(JsonKit.toJsonString(list1));
//            }
//            List<DataMap> list1=  flinkCDC.executeQuery("SHOW JOBS");
//            System.out.println(JsonKit.toJsonString(list1));
//        }catch (Exception e){
//            e.printStackTrace();
//        }
    }
}

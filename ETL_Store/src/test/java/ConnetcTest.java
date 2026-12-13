import com.easy.etl.store.s3.S3StoreClient;

public class ConnetcTest {
    public static void main(String[] args) {
        String endpoint = "http://192.168.54.104:7000";
        String accessKey = "uGOdZMLCsq4yoEl67vqr";
        String secretKey = "lYXoVfnD9b6j7ypMa7iLpeTu8HVxsv30KbasOchI";

        System.out.println("正在连接 RustFS...");
        System.out.println("Endpoint: " + endpoint);
        System.out.println("AccessKey: " + accessKey);
        System.out.println("SecretKey: " + secretKey);

        S3StoreClient client = new S3StoreClient(endpoint, accessKey, secretKey);
        client.uploadContent("easyetl", "/datax/1/1.txt", "12311", true);

        //Hdfs
//        IStoreClient storeClient=new HadoopClient("hdfs://node01:8020");
//        storeClient.uploadContent("easyetl","/datax/1/1.txt","{\"id\": 1001, \"username\": \"你猜\", \"isActive\": true}",true);
//        System.out.println(storeClient.getFileContent("easyetl","/datax/1/1.txt"));
    }
}

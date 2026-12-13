package com.easy.etl.store;

import com.easy.etl.common.conf.Store;
import com.easy.etl.conf.entity.Conf;
import com.easy.etl.em.StoreEnum;
import com.easy.etl.store.s3.S3StoreClient;

import java.awt.*;
import java.util.concurrent.ConcurrentHashMap;

public class StorePools {
    public static final ConcurrentHashMap<String, IStoreClient> storeClientMap = new  ConcurrentHashMap();
    public static IStoreClient getStoreClient(Store store) {
        IStoreClient storeClient=storeClientMap.get(getStoreKey(store));
        if (storeClient!=null){
            return storeClient;
        }
        switch (StoreEnum.getStoreEnum(store.getStoreType())) {
            case RUSTFS:
            case SEAWEEDFS:
                storeClient=new S3StoreClient(store.getEndpoint(), store.getAccessKey(), store.getSecretKey());
                registerStoreClient(store,storeClient);
                break;
        }
        return storeClientMap.get(getStoreKey(store));
    }

    public static void registerStoreClient(Store store, IStoreClient storeClient) {
        storeClientMap.put(getStoreKey(store), storeClient);
    }

    public  static String getStoreKey(Store store){
        return StoreEnum.getStoreEnum(store.getStoreType()).getStoreName().concat("_").concat(store.getConfId());
    }
}


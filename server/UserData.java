package server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserData {
    private final Map<String, Object> personalData = new ConcurrentHashMap<>();

    public void setData(String key, Object value) {
        personalData.put(key, value);
    }

    public Object getData(String key) {
        return personalData.get(key);
    }
}
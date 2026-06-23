package ben.utils;

import java.util.Map;

public class ThreadLocalUtil {

    private static final ThreadLocal<Map<String,Object>> threadlocal=new ThreadLocal<>();

    public static Map<String,Object> get(){
        return threadlocal.get();
    }

    public static void set(Map<String,Object> map){
        threadlocal.set(map);
    }

    public static void remove(){threadlocal.remove();}


}

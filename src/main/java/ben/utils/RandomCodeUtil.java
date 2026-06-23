package ben.utils;

import cn.hutool.core.util.RandomUtil;

public class RandomCodeUtil {

    private static final int LENGTH=6;

    public static String getRandomCode(){
        return RandomUtil.randomString(6);
    }

}

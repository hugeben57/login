package ben.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

import java.util.Date;
import java.util.Map;


public class JwtUtil {

    //密钥
    private static final String SECRET_KEY="ben_leung";

    //过期时间(一个小时)
    private static final long EXPIRATION_TIME=1000 * 60 * 60;

    /**
     * 生成token
     * @param claims
     * @return
     */
    public static String createToken(Map<String,Object> claims){
        return JWT.create()
                .withClaim("claims",claims)
                .withExpiresAt(new Date(System.currentTimeMillis()+EXPIRATION_TIME))
                .sign(Algorithm.HMAC256(SECRET_KEY));
    }

    /**
     * 解析token
     * @param token
     * @return
     */
    public static Map<String,Object> parseToken(String token){
        return JWT.require(Algorithm.HMAC256(SECRET_KEY))
                .build()
                .verify(token)
                .getClaim("claims")
                .asMap();
    }

}

package ben.interceptor;



import ben.utils.JwtUtil;
import ben.utils.ThreadLocalUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Map;

@Slf4j
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    StringRedisTemplate stringRedisTemplate;

    public void sendErrorResponse(HttpServletResponse response,int status,String message) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(message);
    }


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if(request.getMethod().equalsIgnoreCase("OPTIONS")){
            log.info("探路请求");
            response.setStatus(200);
            return true;
        }

        String path = request.getRequestURI();
        // 白名单 — 直接字符串对比，不走 AntPathMatcher，避免匹配问题
        if ("/register".equals(path) || "/login".equals(path) || "/sendCode".equals(path)) {
            log.info("访问白名单路径: {}", path);
            return true;
        }

        String token=request.getHeader("Authorization");

        if(token==null){
            log.info("token为空，拦截用户, path={}", path);
            sendErrorResponse(response,401,"用户未登录");
            return false;
        }

        if(token!=null && token.startsWith("Bearer ")){
            token=token.substring(7);
        }

        String cacheToken=stringRedisTemplate.opsForValue().get(token);
        if(cacheToken==null){
            log.info("token失效，拦截用户");
            sendErrorResponse(response,401,"token已失效，请重新登录");
            return false;
        }
        log.info("用户token是：{}",cacheToken);
        Map<String,Object> claims= JwtUtil.parseToken(token);
        ThreadLocalUtil.set(claims);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清空ThreadLocal中的数据
        ThreadLocalUtil.remove();
    }
}




















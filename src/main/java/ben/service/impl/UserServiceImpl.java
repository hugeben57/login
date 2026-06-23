package ben.service.impl;

import ben.mapper.UserMapper;
import ben.model.Result;
import ben.model.dto.UserLoginDTO;
import ben.model.dto.UserRegisterDTO;
import ben.model.entity.User;
import ben.service.IEmailService;
import ben.service.IUserService;
import ben.utils.JwtUtil;
import ben.utils.ThreadLocalUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Autowired
    private IEmailService emailService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private UserMapper userMapper;

    /**
     * 发送验证码
     * @param email
     * @return
     */
    @Override
    public Result sendCode(String email) {
        String code=emailService.sendCode(email);
        if (code==null){
            return Result.error("邮件发送失败");
        }
        stringRedisTemplate.opsForValue().set("code"+email,code,5, TimeUnit.MINUTES);
        return Result.success();
    }

    /**
     * 验证验证码
     * @param email
     * @param code
     * @return
     */
    @Override
    public boolean verifyCode(String email,String code) {
        String cacheCode=stringRedisTemplate.opsForValue().get("code"+email);
        return cacheCode != null && cacheCode.equals(code);
    }

    /**
     * 用户注册
     * @param userRegisterDTO
     * @return
     */
    @Override
    public Result register(UserRegisterDTO userRegisterDTO) {

        boolean verified=verifyCode(userRegisterDTO.getEmail(),userRegisterDTO.getCode());
        if(!verified){
            return Result.error("验证码错误");
        }

        User userByUsername=userMapper.selectOne(new QueryWrapper<User>()
                .eq("username",userRegisterDTO.getUsername()));
        if (userByUsername!=null){
            return Result.error("该用户已存在（用户名重复）");
        }

        User userByEmail=userMapper.selectOne(new QueryWrapper<User>()
                .eq("email",userRegisterDTO.getEmail()));
        if(userByEmail!=null){
            return Result.error("该用户已存在（邮箱重复）");
        }

        String MD5Password= DigestUtils.md5DigestAsHex(userRegisterDTO.getPassword().getBytes());
        User user=User.builder()
                .userName(userRegisterDTO.getUsername())
                .email(userRegisterDTO.getEmail())
                .password(MD5Password)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        int isInserted=userMapper.insert(user);
        if (isInserted==0){
            return Result.error("用户信息插入失败");
        }
        return Result.success("成功插入用户信息");
    }

    /**
     * 用户登录
     * @param userLoginDTO
     * @return
     */
    @Override
    public Result login(UserLoginDTO userLoginDTO) {
        User user=userMapper.selectOne(new QueryWrapper<User>()
                .eq("email",userLoginDTO.getEmail()));
        //是否有这个用户
        if(user==null){
            return Result.error("该用户不存在");
        }
        //校验密码
        String password=user.getPassword();
        if(!DigestUtils.md5DigestAsHex(userLoginDTO.getPassword().getBytes()).equals(password)){
            return Result.error("密码错误");
        }

        //若校验成功生成令牌
        Map<String,Object> claims=new HashMap<>();
        claims.put("userId",user.getUserId());
        claims.put("userName",user.getUserName());
        String token = JwtUtil.createToken(claims);

        // 将token存入redis
        stringRedisTemplate.opsForValue().set(token, token, 1, TimeUnit.HOURS);
        return Result.success("成功登录",token);
    }

    /**
     * 用户登出
     * @param token
     * @return
     */
    @Override
    public Result logout(String token) {
        Boolean isDeleted=stringRedisTemplate.delete(token);
        if(isDeleted!=null && isDeleted){
            log.info("登出成功");
            return Result.success("登出成功");
        }else{
            return Result.error("登出失败");
        }
    }

    @Override
    public Result deleteAccount() {

        Map<String,Object> userInfoMap= ThreadLocalUtil.get();
        Object userIdObj=userInfoMap.get("userId"); //因为在序列化进token的时候会丢失精度，不再是原来的Long类型
        Long userId = ((Number) userIdObj).longValue();

        if(userMapper.selectById(userId)==null){
            return Result.error("该用户不存在");
        }

        if (userMapper.deleteById(userId)==0){
            return  Result.error("注销失败");
        }
        log.info("用户userId={}已注销",userId);
        return Result.success("删除成功");
    }
}

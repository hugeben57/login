package ben.service;


import ben.model.Result;
import ben.model.dto.UserLoginDTO;
import ben.model.dto.UserRegisterDTO;

public interface IUserService {

    //发送验证码
    Result sendCode(String email);

    //验证验证码
    boolean verifyCode(String email,String code);

    //用户注册
    Result register(UserRegisterDTO userRegisterDTO);

    //用户登录
    Result login(UserLoginDTO userLoginDTO);

    //用户登出
    Result logout(String token);

    //用户注销
    Result deleteAccount();

}

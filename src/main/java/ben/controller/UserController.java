package ben.controller;


import ben.model.Result;
import ben.model.dto.UserLoginDTO;
import ben.model.dto.UserRegisterDTO;
import ben.service.IUserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserController {


    @Autowired
    IUserService userService;

    @GetMapping("/sendCode")
    public Result sendCode(String email){
        return userService.sendCode(email);
    }

    @PostMapping("/register")
    public Result register(@RequestBody  @Valid UserRegisterDTO userRegisterDTO, BindingResult bindingResult){

        if (bindingResult.hasErrors()) {
            StringBuilder message = new StringBuilder("参数校验失败: ");
            bindingResult.getFieldErrors().forEach(error ->
                    message.append(error.getField()).append("-").append(error.getDefaultMessage()).append("; ")
            );
            return Result.error(message.toString());
        }
        return userService.register(userRegisterDTO);
    }

    @PostMapping("/login")
    public Result login(@RequestBody @Valid UserLoginDTO userLoginDTO, BindingResult bindingResult){

        if (bindingResult.hasErrors()) {
            StringBuilder message = new StringBuilder("参数校验失败: ");
            bindingResult.getFieldErrors().forEach(error ->
                    message.append(error.getField()).append("-").append(error.getDefaultMessage()).append("; ")
            );
            return Result.error(message.toString());
        }

        return userService.login(userLoginDTO);
    }

    @PostMapping("/logout")
    public Result logout(@RequestHeader("Authorization") String token){
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return userService.logout(token);
    }

    @GetMapping("/DeleteAcount")
    public Result deleteAcount(){
        return userService.deleteAccount();
    }

}

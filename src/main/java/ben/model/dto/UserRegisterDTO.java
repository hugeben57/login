package ben.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;

@Data
public class UserRegisterDTO implements Serializable {

    private static final long SerialVersionUID= 1L;

    /**
     * 用户名
     * 格式：3-12个字符（字母，数字，下划线，连字符）
     */
    @NotNull(message = "用户名不能为空")
    @Pattern(regexp = "^[0-9a-zA-Z_-]{3,12}$",message = "用户名应为 3-12个字符（字母，数字，下划线，连字符）")
    private String username;

    /**
     * 用户邮箱
     */
    @NotNull(message = "邮箱不能为空")
    @Email(message = "请输入正确的邮箱")
    private String email;

    /**
     * 用户密码
     * 格式：6-16个字符
     */
    @NotNull(message = "密码不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9_-]{6,16}$",message = "密码应为6-16个字符（字母，数字，下划线，连字符）")
    private String password;

    /**
     * 验证码
     */
    @NotNull(message = "请输入验证码")
    private String code;



}

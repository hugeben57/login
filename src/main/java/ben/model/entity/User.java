package ben.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Builder
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("user")
public class User implements Serializable {

    private static final long SerialVersionUID= 1L;

    /**
     * 用户id（主键）
     */
    @TableId(value = "id",type = IdType.AUTO)
    private Long userId;

    /**
     * 用户名
     * 格式：3-12个字符（字母，数字，下划线，连字符）
     */
    @TableField("username")
    @NotNull(message = "用户名不能为空")
    @Pattern(regexp = "^[0-9a-zA-Z_-]{3,12}$",message = "用户名应为 3-12个字符（字母，数字，下划线，连字符）")
    private String userName;

    /**
     * 用户邮箱
     */
    @TableField("email")
    @NotNull(message = "邮箱不能为空")
    @Email(message = "请输入正确的邮箱")
    private String email;

    /**
     * 用户密码
     * 格式：6-16个字符
     */
    @TableField("password")
    @NotNull(message = "密码不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9_-]{6,16}$",message = "密码应为6-16个字符（字母，数字，下划线，连字符）")
    private String password;

    /**
     * 用户手机号
     * 手机号格式：1开头，11位数字
     */
    @TableField("phone")
    @Pattern(regexp = "^1[3456789]\\d{9}$", message = "请输入正确的手机号格式")
    private String phone;

    /**
     * 用户头像
     */
    @TableField("avatar")
    private String userAvatar;

    /**
     * 用户修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 用户更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("update_time")
    private LocalDateTime updateTime;


}

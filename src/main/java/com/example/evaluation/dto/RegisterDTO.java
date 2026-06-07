package com.example.evaluation.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterDTO {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50)
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 100)
    private String password;

    private String phone;
    private String email;

    @NotNull(message = "角色不能为空")
    @Min(0) @Max(2)
    private Integer role;
}

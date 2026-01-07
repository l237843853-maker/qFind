package qfind.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;
    private String password;
    private String role;

    @TableField("nickname") // 对应前端 formData.name
    private String nickname;

    private String avatar;
    private String gender;
    private Integer age;
    private LocalDate birthday;
    private String phone;
    private String email;
    private String city;
    private String address;

    // 职业信息
    private String currentPosition;
    private String workYears;
    private String jobStatus;
    private String expectSalary;
    private String education;
    private String school;
    private String major;
    private String tags;
    private String introduction;

    // 社交信息
    private String github;
    private String wechat;
    //教育经历
    private String primarySchool;
    private String juniorSchool;
    private String seniorSchool;
    private String bachelorSchool;
    private String masterSchool;
    private String doctorSchool;
    private String primaryDate;
    private String juniorDate;
    private String seniorDate;
    private String bachelorDate;
    private String masterDate;
    private String doctorDate;
    private String researchDirection;
}
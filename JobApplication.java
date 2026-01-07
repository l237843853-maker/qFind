package qfind.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("job_application")
public class JobApplication {
    @TableId(type = IdType.AUTO)
    private Integer id;
    @TableField(exist = false)
    private String nickname; // 存用户表查出来的名字
    private Integer userId;    // 投递的用户ID
    private Integer jobId;     // 投递的岗位ID
    private LocalDateTime applyTime; // 投递的时间
    private String status;     // 状态：待查看、已投递、感兴趣、不合适

    @TableField(exist = false)
    private String jobTitle;   // 岗位名称
    @TableField(exist = false)
    private String company;    // 公司名称
}
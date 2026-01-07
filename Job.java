package qfind.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_job")
public class Job {

    @TableId(type = IdType.AUTO)
    private Integer id;
    private String title;
    private String salary;
    private String company;
    private String location;
    private String category;
    private String experience;
    private String education;
    private String description;
    private String recruitNum;
    private String rejectReason;
    private  Integer status;

    public static final int STATUS_PENDING = 0;
    public static final int STATUS_APPROVED = 1;
    public static final int STATUS_REJECTED = 2;
}

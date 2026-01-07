package qfind.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;
import qfind.entity.JobApplication;
import java.util.List;

public interface JobApplicationMapper extends BaseMapper<JobApplication> {

    @Select("SELECT a.*, j.title as jobTitle, j.company, " +
            "u.nickname as nickname " +
            "FROM job_application a " +
            "LEFT JOIN sys_job j ON a.job_id = j.id " +
            "LEFT JOIN sys_user u ON a.user_id = u.id " +
            "ORDER BY a.apply_time DESC")
    List<JobApplication> selectAllMessages();
}
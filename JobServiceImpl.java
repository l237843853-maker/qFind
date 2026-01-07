package qfind.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import qfind.entity.Job;
import qfind.mapper.JobMapper;
import qfind.service.JobService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class JobServiceImpl extends ServiceImpl<JobMapper, Job> implements JobService {

    @Override
    public List<Job> getPublishedJobs(String keyword, String location) {
        LambdaQueryWrapper<Job> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Job::getStatus, Job.STATUS_APPROVED);

        // 关键词搜索 (匹配 职位名称 或 公司名称)
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(Job::getTitle, keyword)
                    .or()
                    .like(Job::getCompany, keyword)
            );
        }

        //  地区筛选 (对应数据库 location 字段)
        if (location != null && !location.isEmpty()) {
            wrapper.eq(Job::getLocation, location);
        }

        wrapper.orderByDesc(Job::getId);

        return this.list(wrapper);
    }
}
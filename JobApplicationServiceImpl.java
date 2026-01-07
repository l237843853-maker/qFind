package qfind.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import qfind.entity.JobApplication;
import qfind.mapper.JobApplicationMapper;
import qfind.service.JobApplicationService;

@Service
public class JobApplicationServiceImpl
        extends ServiceImpl<JobApplicationMapper, JobApplication>
        implements JobApplicationService {
}
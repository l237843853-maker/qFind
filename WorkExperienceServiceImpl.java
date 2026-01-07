package qfind.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import qfind.entity.WorkExperience;
import qfind.mapper.WorkExperienceMapper;
import qfind.service.WorkExperienceService;

@Service
public class WorkExperienceServiceImpl extends ServiceImpl<WorkExperienceMapper, WorkExperience> implements WorkExperienceService {
}
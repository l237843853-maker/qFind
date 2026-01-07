package qfind.service;

import com.baomidou.mybatisplus.extension.service.IService;
import qfind.entity.Job;
import java.util.List;

/**
 * 注意：这里必须是 interface，不能是 class
 * 它是 ServiceImpl 要实现的接口
 */
public interface JobService extends IService<Job> {

    List<Job> getPublishedJobs(String keyword, String location);
}
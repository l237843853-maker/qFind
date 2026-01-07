package qfind.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import qfind.common.Result;
import qfind.entity.Job;
import qfind.entity.JobApplication;
import qfind.entity.JobFilter;
import qfind.mapper.JobApplicationMapper;
import qfind.service.JobService;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

import qfind.service.impl.JobApplicationServiceImpl;
import qfind.util.ExcelUtils;



import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/job")
public class JobController {

    @Resource
    private JobService jobService;
    @Resource
    private JobApplicationMapper jobApplicationMapper;
    @Autowired
    private JobApplicationServiceImpl jobApplicationService;

    /**
     * 获取所有岗位
     */
 @GetMapping("/list")
 public Result list(){
     return Result.success(jobService.list());
 }

    /**
     * 获取已审核的岗位
     */
    @GetMapping("/list/active")
    public Result getActiveJobs() {
        return Result.success(jobService.getPublishedJobs(null, null));
    }
    /**
     * 审核界面显示审核列表
     */
    @GetMapping("/audit/list")
    public Result getAuditList(@RequestParam Integer status){
        LambdaQueryWrapper<Job> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Job::getStatus,status);
        wrapper.orderByDesc(Job::getId);
        return Result.success(jobService.list(wrapper));
    }
    /**
     * 提交审核结果
     */
    @PostMapping("/audit")
    public Result auditJob(@RequestBody Job job){
        boolean success = jobService.updateById(job);
        return success ? Result.success("操作成功") : Result.error("操作失败");
    }
    /**
     * 获取全员投递记录动态
     */
    @GetMapping("/public-messages")
    public Result getPublicMessages() {
        try {
            List<JobApplication> list = jobApplicationMapper.selectAllMessages();
            return Result.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取动态失败：" + e.getMessage());
        }
    }

    /**
     * 申请岗位
     */
    @PostMapping("/apply")
    public Result apply(@RequestBody JobApplication application){
        application.setApplyTime(LocalDateTime.now());
        application.setStatus("已投递");
        return jobApplicationMapper.insert(application) > 0 ?
                Result.success("申请成功") : Result.error("申请失败");
    }
    /**
     * 筛选岗位
     */
    @PostMapping("/filter")
    public Result filter(@RequestBody JobFilter filter){
        LambdaQueryWrapper<Job> queryWrapper = new LambdaQueryWrapper<>();
        if(filter.getSalaryMin()!=null){
            queryWrapper.ge(Job::getSalary,filter.getSalaryMin());
        }
        if (filter.getSalaryMax()!=null){
            queryWrapper.le(Job::getSalary,filter.getSalaryMax());
        }
        if(filter.getLocation()!=null){
            queryWrapper.like(Job::getLocation,filter.getLocation());
        }
        List<Job> list = jobService.list(queryWrapper);
        return Result.success(list);
    }
    /**
     * 新增岗位
     */
    @PostMapping("/add")
    public Result addJob(@RequestBody Job job) {
        job.setStatus(0);
        jobService.save(job);
        return Result.success("提交成功");
    }
    /**
     * 删除岗位
     */
    @DeleteMapping("/del/{id}")
    public Result del(@PathVariable Integer id) {
        boolean removed = jobService.removeById(id);
        if (removed) {
            return Result.success("岗位删除成功");
        } else {
            return Result.error("岗位删除失败");
        }
    }
    /**
     * excel导出
     */
    @GetMapping("/export")
    public void export(HttpServletResponse response) {

        List<JobApplication> list = jobApplicationMapper.selectAllMessages();

        // 表头
        List<Object> head = new ArrayList<>();
        head.add("投递人");
        head.add("公司名称");
        head.add("职位名称");
        head.add("投递时间");
        head.add("状态");


        List<List<Object>> sheetDataList = new ArrayList<>();
        sheetDataList.add(head);

        // 数据行
        for (JobApplication app : list) {
            List<Object> row = new ArrayList<>();
            row.add(app.getNickname());
            row.add(app.getCompany());
            row.add(app.getJobTitle());
            row.add(app.getApplyTime());
            row.add(app.getStatus());
            sheetDataList.add(row);
        }

        ExcelUtils.export(response, "投递记录表", "投递记录", sheetDataList);
    }

    /**
     * excel导入
     */
    @PostMapping("/import")
    public Result importExcel(@RequestParam("file") MultipartFile file) {

        try {
            List<List<String>> data = ExcelUtils.importExcel(file);

            for (int i = 1; i < data.size(); i++) {
                List<String> row = data.get(i);

                JobApplication app = new JobApplication();
                app.setNickname(row.get(0));
                app.setCompany(row.get(1));
                app.setJobTitle(row.get(2));
                app.setApplyTime(
                        LocalDateTime.parse(
                                row.get(3),
                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                        )
                );
                app.setStatus(row.get(4));
                app.setUserId(1);
                app.setJobId(1);

                jobApplicationMapper.insert(app);
            }

            return Result.success("导入成功");

        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }


    @GetMapping("/applications")
    public Result listApplications() {
        List<JobApplication> list = jobApplicationService.list();
        return Result.success(list);
    }


    @GetMapping("/list/public")
    public Result<List<Job>> getPublicJobList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String city
    ) {
        return Result.success(jobService.getPublishedJobs(keyword, city));
    }


}
package qfind.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import qfind.common.Result;
import qfind.entity.SysUser;
import qfind.DTO.LoginDTO;
import qfind.entity.WorkExperience;
import qfind.service.SysUserService;
import qfind.service.WorkExperienceService;
import qfind.util.JwtUtils;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class SysUserController {

    @Resource
    private SysUserService userService;
    @Resource
    private WorkExperienceService workService;
    @Autowired
    private WorkExperienceService workExperienceService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 登录接口
     */
    @PostMapping("/login")

    public Result login(@RequestBody LoginDTO loginDTO) {
        String uuid = loginDTO.getUuid();
        String inputCode = loginDTO.getCaptcha();
        if (uuid == null || inputCode == null) {
            return Result.error("请输入验证码");
        }
        String verifyKey = "captcha:" + uuid;
        String redisCode = stringRedisTemplate.opsForValue().get(verifyKey);
        if (redisCode == null) {
            return Result.error("验证码已过期，请刷新");
        }
        // 判断是否正确（忽略大小写）
        if (!redisCode.equalsIgnoreCase(inputCode)) {
            return Result.error("验证码错误");
        }
        // 验证成功
        stringRedisTemplate.delete(verifyKey);
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, loginDTO.getUsername());

        SysUser user = userService.getOne(queryWrapper);

        if (user != null && user.getPassword().equals(loginDTO.getPassword())) {
            String token = jwtUtils.creatToken(user.getId(),user.getUsername(),user.getRole());//返回数据库一列的完整数据

            Map<String,Object> map = new HashMap<>();
            map.put("token",token );
            map.put("role",user.getRole());
            map.put("username",user.getUsername());
            map.put("id",user.getId());
            return Result.success(map);//对返回前端的数据进行筛选
        }

        return Result.error("用户名或者密码错误");

    }

    /**
     * 注册接口
     */
    @PostMapping("/register")
    public Result register(@RequestBody SysUser user) {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, user.getUsername());
        if (userService.count(queryWrapper) > 0) {
            return Result.error("用户名已存在");
        }

        boolean saved = userService.save(user);
        return saved ? Result.success("注册成功") : Result.error("注册失败");
    }

    /**
     * 获取个人资料
     */
    @GetMapping("/info/{id}")
    public Result<SysUser> getUserInfo(@PathVariable Integer id) {
        SysUser user = userService.getById(id);
        if (user == null) {
            return Result.error("未找到该用户");
        }
        return Result.success(user);
    }

    /**
     * 更新个人资料
     */
    @PostMapping("/update")
    public Result update(@RequestBody SysUser user) {
        if (user.getId() == null) {
            return Result.error("用户ID不能为空");
        }
        boolean updated = userService.updateById(user);
        return updated ? Result.success("资料更新成功") : Result.error("资料更新失败");
    }

    /**
     * 添加个人工作履历
     */
    @PostMapping("/work/add")
    public Result addWork(@RequestBody WorkExperience work) {
        if (work.getUserId() == null) {
            return Result.error("添加失败：关联的用户ID不能为空");
        }

        boolean success = workService.save(work);
        return success ? Result.success("添加成功") : Result.error("添加失败");
    }

    /**
     * 获取用户的工作履历列表
     */
    @GetMapping("/work/list/{userId}")
    public Result getWorkList(@PathVariable("userId") Integer userId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        LambdaQueryWrapper<WorkExperience> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkExperience::getUserId, userId);

        return Result.success(workService.list(queryWrapper));
    }

    /**
     * 删除个人工作履历
     */
    @DeleteMapping("/work/{id}")
    public Result delete(@PathVariable Integer id){
    return  workExperienceService.removeById(id) ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 修改个人工作履历
     */
    @PutMapping("/work/update")
    public  Result update(@RequestBody WorkExperience work){
        return workExperienceService.updateById(work) ? Result.success("修改成功") : Result.error("修改失败");
    }


    /**
     * 根据名字查找个人简历
     */
    @GetMapping("/info/byNickname/{nickname}")
    public Result getUserByNickname(@PathVariable("nickname") String nickname) {

        SysUser user = null;
        try {
            Integer id = Integer.parseInt(nickname);
            user = userService.getById(id);
        } catch (NumberFormatException e) {

        }


        if (user == null) {
            user = userService.getOne(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getNickname, nickname));
        }

        if (user != null) {
            user.setPassword(null);
            return Result.success(user);
        }

        System.out.println("查询失败，收到的参数是: " + nickname);
        return Result.error("未找到该用户的简历信息");
    }

    /**
     * 获取所有用户列表
     */
    @GetMapping("/list")
    public Result list(){
        return Result.success(userService.list());
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteUser (@PathVariable Integer id){
        return userService.removeById(id)?Result.success("删除成功") :Result.error("删除失败");
    }

}
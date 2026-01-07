package qfind.controller;

import com.wf.captcha.SpecCaptcha;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import qfind.DTO.LoginDTO;
import qfind.common.Result;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api")
public class CaptchaController {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @GetMapping("/captcha")
    public Result getCaptcha() {

        SpecCaptcha specCaptcha = new SpecCaptcha(130, 48, 5);
        String code = specCaptcha.text().toLowerCase();

        String uuid = UUID.randomUUID().toString();

        stringRedisTemplate.opsForValue().set("captcha:" + uuid, code, 2, TimeUnit.MINUTES);

        Map<String, String> data = new HashMap<>();
        data.put("uuid", uuid);
        data.put("img", specCaptcha.toBase64());
        return Result.success(data);
    }  //验证码接口

    @PostMapping("/login")
    public Result login(@RequestBody LoginDTO loginDTO) {
        // 从 Redis 获取验证码
        String serverCode = stringRedisTemplate.opsForValue().get("captcha:" + loginDTO.getUuid());

        if (serverCode == null) {
            return Result.error("验证码已过期");
        }
        if (!serverCode.equalsIgnoreCase(loginDTO.getCaptcha())) {
            return Result.error("验证码错误");
        }

        stringRedisTemplate.delete("captcha:" + loginDTO.getUuid());

        return Result.success("登录成功");
    }
}




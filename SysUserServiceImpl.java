package qfind.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service; // 确保导入了
import qfind.entity.SysUser;
import qfind.mapper.SysUserMapper;
import qfind.service.SysUserService;

@Service //
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
}
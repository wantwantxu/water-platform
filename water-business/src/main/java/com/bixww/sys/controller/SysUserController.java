package com.bixww.sys.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.ShearCaptcha;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.bixww.secure.annotation.Inner;
import com.bixww.secure.http.GetToken;
import com.bixww.secure.util.SecurityUtils;
import com.bixww.sys.config.ExcelListener;
import com.bixww.sys.dto.SysMenuDto;
import com.bixww.sys.dto.SysOauthClientDetailsDto;
import com.bixww.sys.dto.SysUserDto;
import com.bixww.sys.model.SysRole;
import com.bixww.sys.model.SysUser;
import com.bixww.sys.model.SysUsersDepts;
import com.bixww.sys.model.SysUsersRoles;
import com.bixww.sys.query.OathClientQuery;
import com.bixww.sys.query.SysRoleQuery;
import com.bixww.sys.query.SysUserClearFieldQuery;
import com.bixww.sys.query.SysUserQuery;
import com.bixww.sys.service.*;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;


/**
 * @author water-platform
 * @description 系统用户Controller
 * @date 2020-04-17 14:47:30
 */
@RestController
@Api(tags = "SysUserController", description = "系统用户")
@RequestMapping(value = "/sysUser")
public class SysUserController {

    private static final Logger log = LoggerFactory.getLogger(SysUserController.class);
    @Autowired
    private SysRoleService sysRoleService;
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private SysUsersDeptsService sysUsersDeptsService;
    @Autowired
    private SysUsersRolesService sysUsersRolesService;
    @Autowired
    private SysOauthClientDetailsService sysOauthClientDetailsService;
    @Value("${platform.auth.oauth.token.url:}")
    private String oauthTokenUrl;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @ApiOperation(value = "单点登录以后返回token")
    @RequestMapping(value = "/ssoLogin", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<String> ssoLogin(OathClientQuery oathClientQuery) {
        String clientId = oathClientQuery.getClientId();
        String code = oathClientQuery.getCode();
        SysOauthClientDetailsDto sysOauthClientDetailsDto = sysOauthClientDetailsService.get(clientId);
        if (null != sysOauthClientDetailsDto) {
            GetToken getToken = new GetToken();
            String res = getToken.http(oauthTokenUrl, sysOauthClientDetailsDto.getClientId(), sysOauthClientDetailsDto.getClientSecret(), sysOauthClientDetailsDto.getWebServerRedirectUri(), code);
            return CommonResult.success(res);
        }
        return CommonResult.failed("没有找到[" + clientId + "]信息！");
    }

    @ApiOperation(value = "注销")
    @RequestMapping(value = "/logout", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Object> logout() {
        return CommonResult.success(null);
    }


    @ApiOperation("系统用户分页查询")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysUserDto>> list(SysUserQuery query) {
        List<SysUserDto> sysUserDtos = sysUserService.list(query);
        return CommonResult.success(sysUserDtos);
    }

    /**
     * 获取当前用户全部信息
     *
     * @return 用户信息
     */
    @GetMapping(value = {"/info"})
    public CommonResult<SysUserDto> info() {
        String username = SecurityUtils.getUser().getUsername();
        SysUserDto sysUserDto = sysUserService.getByUsername(username);
        //获取用户id
        String id = sysUserDto.getId();
        //通过id查询角色id
        List<SysUsersRoles> sysUsersRoles = sysUsersRolesService.listByUserId(id);
        if (CollectionUtils.isNotEmpty(sysUsersRoles)) {
            String roleId = sysUsersRoles.get(0).getRoleId();
            SysRoleQuery sysRoleQuery = new SysRoleQuery();
            sysRoleQuery.setId(roleId);
            //角色id查询角色信息
            List<SysRole> list = sysRoleService.list(sysRoleQuery);
            String roleName = list.get(0).getName();
            sysUserDto.setRoleName(roleName);
            sysUserDto.setRoleId(roleId);
        }
        if (sysUserDto == null) {
            return CommonResult.failed("未查询到用户信息！");
        }
        return CommonResult.success(sysUserDto);
    }

    @Inner
    @ApiOperation("系统用户信息详情")
    @GetMapping("/info/{username}")
    public CommonResult<SysUserDto> info(@PathVariable String username) {
        SysUserDto sysUserDto = sysUserService.getByUsername(username);
        return CommonResult.success(sysUserDto);
    }

    /**
     * 新增
     *
     * @author water-platform
     * @date 2020/04/17
     **/
    @ApiOperation("系统用户新增")
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SysUserDto sysUserDto) {
        //保证username不重复添加
        SysUser oldSysUser = sysUserService.selectUserByUsername(sysUserDto);
        if (oldSysUser != null) {
            return CommonResult.failed("用户名已存在！");
        }
        return CommonResult.success(sysUserService.insertSysUser(sysUserDto));
    }

    /**
     * 刪除
     *
     * @author water-platform
     * @date 2020/04/17
     **/
    @ApiOperation("系统用户删除")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> delete(@RequestBody SysUserQuery query) {
        //无法删除管理员用户
        if (query.getId().equals("1")) {
            return CommonResult.failed(403, "admin无法被删除!");
        }
        int count = sysUserService.delete(query);
        return CommonResult.success(count);
    }

    /**
     * 删除多项
     */
    @PostMapping("/deleteMultiple")
    @ApiOperation(value = "批量删除")
    @ResponseBody
    public CommonResult<Integer> delete(@RequestBody ArrayList<String> userList) {
        try {
            return CommonResult.success(sysUserService.delete(userList));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    /**
     * 更新
     *
     * @author water-platform
     * @date 2020/04/17
     **/
    @ApiOperation("根据id修改用户")
    @RequestMapping("/updateById")
    @ResponseBody
    public CommonResult<Integer> update(@Valid @RequestBody SysUserDto sysUserDTO) {
        int count = sysUserService.update(sysUserDTO);
        //根据用户id修改中间表数据 users_depts
        String id = sysUserDTO.getId();
        List<SysUsersDepts> sysUsersDepts = sysUsersDeptsService.listByUserId(id);
        for (SysUsersDepts sysUsersDept : sysUsersDepts) {
            sysUsersDept.setDeptId(sysUserDTO.getDeptId());
            sysUsersDeptsService.update(sysUsersDept);
        }
        //根据用户id修改中间表数据 users_roles
        List<SysUsersRoles> sysUsersRoles = sysUsersRolesService.listByUserId(id);
        for (SysUsersRoles sysUsersRole : sysUsersRoles) {
            sysUsersRole.setRoleId(sysUserDTO.getRoleId());
            sysUsersRolesService.update(sysUsersRole);
        }
        return CommonResult.success(count);
    }

    @ApiOperation("根据id清空用户字段")
    @PostMapping("/clearField")
    @ResponseBody
    public CommonResult<Integer> clearField(@RequestBody SysUserClearFieldQuery query) {
        String id = query.getId();
        String field = query.getField();
        return CommonResult.success(sysUserService.clearField(id, field));
    }


    @ApiOperation("获取用户有权限的资源")
    @RequestMapping(value = "/listResource", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysMenuDto>> listResource(@RequestParam(value = "sysId", required = false) String sysId) {
        List<SysMenuDto> permissionList = sysUserService.listResource(SecurityUtils.getUser().getId(), sysId);
        return CommonResult.success(permissionList);
    }

    @ApiOperation("获取用户信息详情,用户权限的资源")
    @RequestMapping(value = "/getList", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<Map<String, Object>> getList(@RequestParam(value = "sysId", required = false) String sysId) {

        Map<String, Object> map = new HashMap<>();

        //获取用户的详情
        String username = SecurityUtils.getUser().getUsername();
        SysUserDto sysUserDto = sysUserService.getByUsername(username);
        //获取用户id
        String id = sysUserDto.getId();
        //通过id查询角色id
        List<SysUsersRoles> sysUsersRoles = sysUsersRolesService.listByUserId(id);
        if (com.bixww.xcommon.util.CollectionUtils.isNotEmpty(sysUsersRoles)) {
            String roleId = sysUsersRoles.get(0).getRoleId();
            SysRoleQuery sysRoleQuery = new SysRoleQuery();
            sysRoleQuery.setId(roleId);
            //角色id查询角色信息
            List<SysRole> list = sysRoleService.list(sysRoleQuery);
            String roleName = list.get(0).getName();
            sysUserDto.setRoleName(roleName);
            sysUserDto.setRoleId(roleId);
        }

        //获取用户的资源（支持sysId过滤）
        List<SysMenuDto> permissionList = sysUserService.listResource(SecurityUtils.getUser().getId(), sysId);

        map.put("info", sysUserDto);
        map.put("menu", permissionList);

        return CommonResult.success(map);
    }


    @ApiOperation("导入用户信息")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Object> importExcel(MultipartFile file) throws IOException {
        //for (int index = 0; index < files.size(); index++) {
        //    MultipartFile file = files.get(index);
        EasyExcel.read(file.getInputStream(), SysUserDto.class, new ExcelListener()).sheet().doRead();
        //}
        return CommonResult.success(null);
    }

    @GetMapping("/code/getCode")
    public void getCode(HttpServletResponse response, String codeId) {
        //定义图形验证码的长、宽、验证码字符数、干扰线宽度
        ShearCaptcha shearCaptcha = CaptchaUtil.createShearCaptcha(150, 50, 4, 3);
        response.setContentType("image/jpeg");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-cache");
//        String codeId = UUID.randomUUID().toString().replace("-", "");
//        log.info("生成验证码 codeId：{} ，code:{}",codeId, shearCaptcha.getCode());
        stringRedisTemplate.opsForValue().set(codeId, shearCaptcha.getCode(), 60, TimeUnit.SECONDS);
//        response.setHeader("codeId",codeId);
        try {
            //输出
            shearCaptcha.write(response.getOutputStream());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    @ApiOperation("验证验证码")
    @RequestMapping(value = "/code/verifyCode", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<Object> verifyCode(SysUserQuery query) {
        String codeId = query.getCodeId();
        String code = query.getCode();
        String username = query.getUsername();
        String message = null;
//        if (redisService.hasKey(username + "_lock")) {
//            return CommonResult.failed("你输入的账号密码错误次数太多,账号已被锁定");
//        }
        String redisCode = stringRedisTemplate.opsForValue().get(codeId);
//        redisService.remove(codeId);
        if (StringUtils.isNotBlank(redisCode) && code.equals(redisCode)) {
//            int number = 0;
//            if (redisService.hasKey(username + "_time")) {
//                number = Integer.parseInt(redisService.get(username + "_time"));
//            }
//            number++;
//            if (number > 4) {
//                redisService.setMessage(username + "_lock", LocalDateTime.now().toString(),60 * 5);
//                redisService.remove(username + "_time");
//            } else {
//                redisService.setMessage(username + "_time", String.valueOf(number), 60*5);
//            }
        } else {
            return CommonResult.failed("验证失败,请重新输入");
        }
        return CommonResult.success();
    }
}

// Copyright (c) [2023~2025] [ClkLog/上海至存网络科技有限公司]. All rights reserved.
// 
// This program is made available under the terms of the [ClkLog] License
// which accompanies this distribution, can be obtained from the root directory of this project.
//  
// 产品名称：ClkLog
// 产品型号：CDP企业版2.0
// 授权方：上海至存网络科技有限公司
// 受权方：福建省亿力信息技术有限公司
// 授权ID：CLKLOG-CDP2.0-C5675A2F
// 版本号：V2.2.2
// 发布时间：2025-12-30

package com.zcunsoft.clklog.sysmgmt.services;

import com.zcunsoft.clklog.common.model.LoginUser;
import com.zcunsoft.clklog.common.model.UserInfo;
import com.zcunsoft.clklog.common.utils.SecurityUtils;
import com.zcunsoft.clklog.security.service.TokenService;
import com.zcunsoft.clklog.sysmgmt.assemblers.MenuAssembler;
import com.zcunsoft.clklog.sysmgmt.domains.UserLogin;
import com.zcunsoft.clklog.sysmgmt.domains.UserProjectRole;
import com.zcunsoft.clklog.sysmgmt.dto.AuthMenuQueryDTO;
import com.zcunsoft.clklog.sysmgmt.dto.MenuTree;
import com.zcunsoft.clklog.sysmgmt.dto.UserInfoDTO;
import com.zcunsoft.clklog.sysmgmt.dto.UserLoginDTO;
import com.zcunsoft.clklog.sysmgmt.models.enums.ChildType;
import com.zcunsoft.clklog.sysmgmt.models.enums.ErrorCode;
import com.zcunsoft.clklog.sysmgmt.models.response.ResponseBase;
import com.zcunsoft.clklog.sysmgmt.repository.IUserLoginRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 认证服务.
 */
@Service
@Transactional("mysqlTransactionManager")
public class AuthServiceImpl implements IAuthService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final TokenService tokenService;

    private final ICodeService codeService;

    private final IUserLoginRepository userLoginRepository;

    private final IMenuService menuService;

    private final IAppService appService;

    private final IRoleService roleService;

    private final IRelationService relationService;

    private final IUserProjectRoleService userProjectRoleService;

    private final AuthenticationManager authenticationManager;

    public AuthServiceImpl(ICodeService codeService, IUserLoginRepository userLoginRepository,
                           AuthenticationManager authenticationManager, TokenService tokenService, IAppService appService,
                           IMenuService menuService, IRoleService roleService, IUserProjectRoleService userProjectRoleService,
                           IRelationService relationService) {
        this.codeService = codeService;
        this.userLoginRepository = userLoginRepository;
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.appService = appService;
        this.menuService = menuService;
        this.roleService = roleService;
        this.userProjectRoleService = userProjectRoleService;
        this.relationService = relationService;
    }

    @Override
    public boolean check(String token, String uri, String apiName) {
        return true;
    }

    @Override
    public ResponseBase<UserInfoDTO> login(UserLoginDTO usrLogin) {
        UserInfoDTO userInfo = null;
        ErrorCode code = ErrorCode.UserLoginFailed;
        try {
            // 用户验证
            Authentication authentication = null;
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(usrLogin.getUsername(), usrLogin.getPassword()));
            LoginUser loginUser = (LoginUser) authentication.getPrincipal();
            String token = tokenService.createToken(loginUser);
            userInfo = new UserInfoDTO();
            userInfo.setToken(token);
            userInfo.setDisplayName(loginUser.getUser().getDisplayName());
            userInfo.setUserName(loginUser.getUsername());
            UserLogin userLogin = new UserLogin();
            userLogin.setUserName(usrLogin.getUsername());
            userLogin.setCreateTime(new Timestamp(System.currentTimeMillis()));
            userLogin.setToken(token);
            userLoginRepository.save(userLogin);
            Set<String> adminName = new HashSet<>(Arrays.asList("clklog", "admin"));
            if (!adminName.contains(usrLogin.getUsername())) {
                userInfo.setProjectNameList(
                        userProjectRoleService.selectProjectNameListByUserId(loginUser.getUserId()));
            }
            code = ErrorCode.Success;
        } catch (Exception e) {
            logger.error("", e);
            if (e instanceof BadCredentialsException) {
                code = ErrorCode.WrongPassword;
            }
        }
        ResponseBase<UserInfoDTO> resp = new ResponseBase<UserInfoDTO>(code, codeService.getMessage(code), userInfo);
        return resp;
    }

    @Override
    public ResponseBase<HashMap<String, Object>> getUser() {
        UserInfoDTO userInfo = null;
        ErrorCode code = ErrorCode.UserLoginFailed;
        HashMap<String, Object> map = new HashMap<>();
        try {
            UserInfo user = SecurityUtils.getLoginUser().getUser();

            userInfo = new UserInfoDTO();
            userInfo.setDisplayName(user.getDisplayName());
            userInfo.setUserName(user.getUserName());

            // 角色集合
            Set<String> roles = new HashSet<>();
            roles.add("admin");
            // 权限集合
            Set<String> permissions = new HashSet<>();
            map = new HashMap<>();
            map.put("user", userInfo);
            map.put("roles", roles);
            map.put("permissions", permissions);

            code = ErrorCode.Success;
        } catch (Exception e) {
            logger.error("", e);
            if (e instanceof BadCredentialsException) {
                code = ErrorCode.WrongPassword;
            }
        }
        ResponseBase<HashMap<String, Object>> resp = new ResponseBase<>(code, codeService.getMessage(code), map);
        return resp;
    }

    @Override
    public ResponseBase<List<MenuTree>> getMenuList(AuthMenuQueryDTO authMenuQueryDTO) {
        List<MenuTree> menulist = new ArrayList<MenuTree>();
        try {
            List<UserProjectRole> userProjectRoles = userProjectRoleService
                    .selectListByUserIdAndProjectName(authMenuQueryDTO.getUserId(), authMenuQueryDTO.getProjectName());
            // 获取角色
            List<String> roleList = userProjectRoles.stream().map(UserProjectRole::getRoleId)
                    .collect(Collectors.toList());
            // 针对admin用户，获取额外赋予的角色（系统管理员）
            List<String> rolelist2 = relationService.getChildren(authMenuQueryDTO.getUserId(), ChildType.UserRole);
            roleList.addAll(rolelist2);
            // 获取菜单结构
            menulist = MenuAssembler.buildTreeMenu(menuService.getMenuPathListByRoleIds(roleList));
        } catch (Exception e) {
            logger.error("", e);
        }
        ResponseBase<List<MenuTree>> resp = new ResponseBase<>(ErrorCode.Success,
                codeService.getMessage(ErrorCode.Success), menulist);
        return resp;
    }

    @Override
    public ResponseBase<List<MenuTree>> getMenuAllList(String appId) {
        List<MenuTree> menuList = menuService.load(appId).getData().get(0).getChildren();
        ResponseBase<List<MenuTree>> resp = new ResponseBase<>(ErrorCode.Success,
                codeService.getMessage(ErrorCode.Success), menuList);
        return resp;
    }
}

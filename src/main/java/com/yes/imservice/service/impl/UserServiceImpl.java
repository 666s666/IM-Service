package com.yes.imservice.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yes.imservice.enums.ErrorCode;
import com.yes.imservice.exception.BizException;
import com.yes.imservice.mapper.UserMapper;
import com.yes.imservice.proj.dto.LoginDTO;
import com.yes.imservice.proj.dto.PageDTO;
import com.yes.imservice.proj.dto.RegisterDTO;
import com.yes.imservice.proj.entity.User;
import com.yes.imservice.proj.entity.UserInfo;
import com.yes.imservice.proj.result.PageResult;
import com.yes.imservice.proj.vo.LoginVO;
import com.yes.imservice.proj.vo.RegisterVO;
import com.yes.imservice.service.UserService;
import com.yes.imservice.utils.JwtUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    private final int MAX_PAGE_SIZE = 50;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    JwtUtils jwtUtils;

    @Override
    public RegisterVO add(RegisterDTO registerDTO) {
        User userTest = query().eq("username", registerDTO.getUsername()).one();
        if (userTest != null) {
            throw new BizException(ErrorCode.USERNAME_ALREADY_EXISTS.getCode(), "user ready exist");
        }
        User user = new User();
        BeanUtils.copyProperties(registerDTO, user);
        String passWord = passwordEncoder.encode(user.getPassword());
        user.setPassword(passWord);
        user.setStatus(0);
        if (user.getNickname() == null || user.getNickname().isEmpty()) {
            user.setNickname(user.getUsername());
        }
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        try {
            save(user);
        } catch (DuplicateKeyException e) {
            throw new BizException(ErrorCode.USERNAME_ALREADY_EXISTS.getCode(), "用户名已存在");
        }

        RegisterVO registerVO = new RegisterVO();
        BeanUtils.copyProperties(user, registerVO);
        registerVO.setUserId(user.getId());
        return registerVO;
    }

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        User user = query().eq("username", loginDTO.getUsername()).one();
        if (user == null || user.getStatus() == 1 || !passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "用户名或密码错误");
        }
        LoginVO login = new LoginVO();
        login.setAccessToken(jwtUtils.create(user.getId(), user.getUsername()));
        login.setExpiresIn(168 * 3600L);
        UserInfo userInfo = new UserInfo();
        BeanUtils.copyProperties(user, userInfo);
        userInfo.setUserId(user.getId());
        login.setUserInfo(userInfo);
        return login;

    }

    @Override
    public UserInfo getByUserId(Long userId) {
        User user = query().eq(true, "id", userId).eq(true, "status", 0).one();
        if (user == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), ErrorCode.NOT_FOUND.getMessage());
        }
        UserInfo userInfo = new UserInfo();
        BeanUtils.copyProperties(user, userInfo);
        userInfo.setUserId(user.getId());
        return userInfo;
    }

    @Override
    public PageResult page(PageDTO pageDTO) {
        if (pageDTO.getKeyword().isEmpty()) {
            return new PageResult(0, List.of());
        }
        int pageSize = Math.min(pageDTO.getPageSize(), MAX_PAGE_SIZE);
        Page<User> page = lambdaQuery()
                .eq(User::getStatus, 0)
                .and(q -> q.like(User::getUsername, pageDTO.getKeyword().trim())
                        .or()
                        .like(StringUtils.hasText(pageDTO.getKeyword().trim()), User::getUsername, pageDTO.getKeyword()))
                .orderByDesc(User::getCreateTime)
                .page(new Page<User>(pageDTO.getPage(), pageSize));
        List<UserInfo> list = page.getRecords().stream().map(this::convert).collect(Collectors.toList());
        PageResult pr = new PageResult();
        pr.setList(list);
        pr.setTotal(page.getTotal());
        return pr;
    }

    private UserInfo convert(User user) {
        UserInfo userInfo = new UserInfo();
        BeanUtils.copyProperties(user, userInfo);
        userInfo.setUserId(user.getId());
        return userInfo;
    }
}

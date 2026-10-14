package com.yes.imservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yes.imservice.enums.ErrorCode;
import com.yes.imservice.exception.BizException;
import com.yes.imservice.mapper.UserMapper;

import com.yes.imservice.proj.dto.LoginDTO;
import com.yes.imservice.proj.dto.RegisterDTO;
import com.yes.imservice.proj.entity.User;
import com.yes.imservice.proj.entity.UserInfo;
import com.yes.imservice.proj.vo.LoginVO;
import com.yes.imservice.proj.vo.RegisterVO;
import com.yes.imservice.service.UserService;
import com.yes.imservice.utils.JwtUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    JwtUtils jwtUtils;
    @Override
    public RegisterVO add(RegisterDTO registerDTO) {
        User userTest = query().eq("user_name",registerDTO.getUsername()).one();
        if(userTest!=null){
            throw new DuplicateKeyException("用户名已存在");
        }
        User user = new User();
        BeanUtils.copyProperties(registerDTO,user);
        String passWord = passwordEncoder.encode( user.getPassword());
        user.setPassword(passWord);
        user.setStatus(0);
        if(user.getNickname()==null|| user.getNickname().isEmpty()){
            user.setNickname(user.getUsername());
        }
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        save(user);
        RegisterVO registerVO = new RegisterVO();
        BeanUtils.copyProperties(user,registerVO);
        registerVO.setUserId(user.getId());
        return registerVO;
    }

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        User user = query().eq("username",loginDTO.getUsername()).one();
        if(user != null){
            throw new BizException(ErrorCode.USERNAME_ALREADY_EXISTS.getCode(), ErrorCode.USERNAME_ALREADY_EXISTS.getMessage());
        }
        LoginVO login = new LoginVO();
        login.setAccessToken(jwtUtils.create(user.getId(),user.getUsername()));
        login.setExpired(168*3600L);
        UserInfo userInfo = new UserInfo();
        BeanUtils.copyProperties(user,userInfo);
        login.setUserInfo(userInfo);
        return login;

    }
}

package com.yes.imservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yes.imservice.mapper.UserMapper;

import com.yes.imservice.proj.dto.RegisterDTO;
import com.yes.imservice.proj.entity.User;
import com.yes.imservice.proj.vo.RegisterVO;
import com.yes.imservice.service.UserService;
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
    @Override
    public RegisterVO add(RegisterDTO registerDTO) {
        User userTest = query().eq("user_name",registerDTO.getUserName()).one();
        if(userTest!=null){
            throw new DuplicateKeyException("用户名已存在");
        }
        User user = new User();
        BeanUtils.copyProperties(user,registerDTO);
        String passWord = passwordEncoder.encode( user.getPassWord());
        user.setPassWord(passWord);
        user.setStatus(0);
        if(user.getNickName()==null|| user.getNickName().isEmpty()){
            user.setNickName(user.getUserName());
        }
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        save(user);
        RegisterVO registerVO = new RegisterVO();
        BeanUtils.copyProperties(registerVO,user);
        return registerVO;
    }
}

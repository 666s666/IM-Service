package com.yes.imservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yes.imservice.proj.dto.LoginDTO;
import com.yes.imservice.proj.dto.RegisterDTO;
import com.yes.imservice.proj.entity.User;
import com.yes.imservice.proj.vo.LoginVO;
import com.yes.imservice.proj.vo.RegisterVO;


public  interface UserService extends IService<User> {
    RegisterVO add(RegisterDTO registerDTO);
    LoginVO login(LoginDTO loginDTO);
}

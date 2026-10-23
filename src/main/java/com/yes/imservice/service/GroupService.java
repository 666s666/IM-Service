package com.yes.imservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yes.imservice.proj.dto.CreateGroupDTO;
import com.yes.imservice.proj.entity.Group;
import com.yes.imservice.proj.vo.CreateGroupVO;

public interface GroupService extends IService<Group> {
    CreateGroupVO create(CreateGroupDTO dto);
}

package com.yes.imservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yes.imservice.proj.dto.CreateGroupDTO;
import com.yes.imservice.proj.entity.Group;
import com.yes.imservice.proj.vo.CreateGroupVO;
import com.yes.imservice.proj.vo.MembersVO;

import java.util.List;

public interface GroupService extends IService<Group> {
    CreateGroupVO create(CreateGroupDTO dto);

    void invite(long groupId, List<Long> userIds);

    MembersVO list(long groupId);

    void secession(long groupId);

    void delete(long userId, long groupId);
}

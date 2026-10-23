package com.yes.imservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yes.imservice.context.UserContext;
import com.yes.imservice.mapper.GroupMapper;
import com.yes.imservice.proj.dto.CreateGroupDTO;
import com.yes.imservice.proj.entity.Group;
import com.yes.imservice.proj.vo.CreateGroupVO;
import com.yes.imservice.service.ConversationsService;
import com.yes.imservice.service.GroupService;
import com.yes.imservice.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class GroupServiceImpl extends ServiceImpl<GroupMapper, Group> implements GroupService {
    private final int MAX_MEMBER = 50;
    @Autowired
    GroupMapper groupMapper;
    @Autowired
    UserService userService;
    @Autowired
    ConversationsService conversationsService;

    @Override
    public CreateGroupVO create(CreateGroupDTO dto) {
        Group group = new Group();
        BeanUtils.copyProperties(dto, group);
        Long userId = UserContext.getId();
        group.setOwnerId(userId);
        group.setMaxMember(MAX_MEMBER);
        save(group);

        CreateGroupVO vo = new CreateGroupVO();
        BeanUtils.copyProperties(group, vo);
        return vo;
    }
}

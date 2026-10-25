package com.yes.imservice.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yes.imservice.context.UserContext;
import com.yes.imservice.enums.ConversationType;
import com.yes.imservice.enums.ErrorCode;
import com.yes.imservice.exception.BizException;
import com.yes.imservice.mapper.GroupMapper;
import com.yes.imservice.proj.dto.CreateGroupDTO;
import com.yes.imservice.proj.entity.*;
import com.yes.imservice.proj.vo.CreateGroupVO;
import com.yes.imservice.proj.vo.GroupMemberVO;
import com.yes.imservice.proj.vo.MembersVO;
import com.yes.imservice.service.ConversationsService;
import com.yes.imservice.service.GroupService;
import com.yes.imservice.service.MemberService;
import com.yes.imservice.service.UserService;
import com.yes.imservice.utils.TimeUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Service
public class GroupServiceImpl extends ServiceImpl<GroupMapper, Group> implements GroupService {
    private final int MAX_MEMBER = 500;
    @Autowired
    GroupMapper groupMapper;
    @Autowired
    UserService userService;
    @Autowired
    MemberService memberService;
    @Autowired
    ConversationsService conversationsService;

    @Override
    @Transactional
    public CreateGroupVO create(CreateGroupDTO dto) {
        if (dto == null || dto.getName() == null || dto.getMemberIds() == null) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), ErrorCode.BAD_REQUEST.getMessage());
        }
        Group group = new Group();
        BeanUtils.copyProperties(dto, group);
        Long userId = UserContext.getId();
        group.setOwnerId(userId);
        group.setMaxMember(MAX_MEMBER);
        Conversation conversation = new Conversation();
        LocalDateTime now = LocalDateTime.now();
        conversation.setCreateTime(now);
        conversation.setType(ConversationType.GROUP.getCode());
        save(group);
        conversationsService.save(conversation);
        memberService.adds(List.of(userId), group.getConversationId(), now);

        memberService.adds(dto.getMemberIds(), conversation.getId(), now);


        CreateGroupVO vo = new CreateGroupVO();
        BeanUtils.copyProperties(group, vo);
        for (long id : dto.getMemberIds()) {
            GroupMember m = new GroupMember();
            User user = userService.getById(id);
            m.setNickname(user.getNickname());
            m.setRole(0);
            m.setUserId(id);
            vo.getMembers().add(m);
        }
        User user = userService.getById(userId);
        GroupMember m = new GroupMember();
        m.setRole(1);
        m.setUserId(userId);
        m.setNickname(user.getNickname());
        vo.setMembers(new ArrayList<>());
        vo.getMembers().add(m);

        vo.setGroupId(group.getId());

        return vo;
    }

    @Override
    @Transactional
    public void invite(long groupId, List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), ErrorCode.BAD_REQUEST.getMessage());
        }
        MembersVO m = list(groupId);
        if (m.getMembers().size() >= MAX_MEMBER) {
            throw new BizException(ErrorCode.TOO_MANY_REQUESTS.getCode(), "群聊用户达到限度");
        }
        Group group = getById(groupId);
        if (group == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), ErrorCode.NOT_CONVERSATION_MEMBER.getMessage());
        }
        Member member = memberService.query().eq("conversation_id", group.getConversationId())
                .eq("user_id", UserContext.getId()).one();
        if (member == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "邀请者不属于该群聊");

        }
        LocalDateTime now = LocalDateTime.now();
        memberService.adds(userIds, group.getConversationId(), now);
    }

    @Override
    public MembersVO list(long groupId) {
        Group group = getById(groupId);
        if (group == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "群聊不存在");
        }
        Conversation conversation = conversationsService.getById(group.getConversationId());
        if (conversation == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), ErrorCode.NOT_CONVERSATION_MEMBER.getMessage());
        }
        List<Member> members = memberService.query().eq("conversation_id", group.getConversationId())

                .eq("status", 0).list();
        MembersVO memberVO = new MembersVO();
        List<GroupMemberVO> list = new ArrayList<>();
        for (Member m : members) {
            long userId = m.getUserId();
            User user = userService.getById(userId);
            GroupMemberVO vo = new GroupMemberVO();
            vo.setUserId(userId);
            vo.setAvatar(user.getAvatar());
            vo.setNickname(user.getNickname());
            vo.setRole(m.getUserId() == group.getOwnerId() ? 1 : 0);
            vo.setJoinTime(TimeUtils.toMillis(m.getCreateTime()));
            list.add(vo);
        }
        memberVO.setMembers(list);
        return memberVO;
    }

    @Override
    public void secession(long groupId) {

        Long userId = UserContext.getId();
        Group group = getById(groupId);
        if (userId == group.getOwnerId()) {
            throw new BizException(ErrorCode.FORBIDDEN.getCode(), "是群主");
        }
        checkAndRemove(userId, group);

    }

    private void checkAndRemove(Long userId, Group group) {


        long conversationId = group.getConversationId();
        Conversation conversation = conversationsService.getById(conversationId);
        if (conversation == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "会话未发现");
        }
        Member member = memberService.query().eq("conversation_id", conversationId).eq("user_id", userId).one();
        if (member == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "该用户不是该群聊用户");
        }
        removeMember(userId, conversationId);
    }

    private void removeMember(long userId, long conversationId) {
        boolean ok = memberService.update(
                Wrappers.<Member>update()
                        .eq("conversation_id", conversationId)
                        .eq("user_id", userId)
                        .eq("status", 0)
                        .set("status", 1)
        );
        if (!ok) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), ErrorCode.NOT_FOUND.getMessage());
        }
    }

    @Override
    public void delete(long userId, long groupId) {
        Long id = UserContext.getId();
        Group group = getById(groupId);
        if (group == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), ErrorCode.NOT_FOUND.getMessage());
        }
        if (id == group.getOwnerId()) {
            throw new BizException(ErrorCode.FORBIDDEN.getCode(), "是群主");
        }
        if (userId == group.getOwnerId()) {
            throw new BizException(44001, "不能移除群主");
        }


        checkAndRemove(userId, group);
    }
}




package com.yes.imservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yes.imservice.context.UserContext;
import com.yes.imservice.enums.ErrorCode;
import com.yes.imservice.exception.BizException;
import com.yes.imservice.mapper.MemberMapper;
import com.yes.imservice.proj.entity.Member;
import com.yes.imservice.service.MemberService;
import com.yes.imservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {
    @Autowired
    UserService userService;

    @Override
    public void adds(List<Long> ids, long conversationId, LocalDateTime now) {
        Long userId = UserContext.getId();
        for (Long id : ids) {
            if (id == null || id <= 0) {
                throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "成员 ID 非法");
            }
            if (userService.getById(id) == null) {
                throw new BizException(ErrorCode.NOT_FOUND.getCode(), "用户不存在: " + id);
            }
            boolean exist = query().eq("conversation_id", conversationId)
                    .eq("user_id", id).count() > 0;
            if (exist) continue;
            Member member = new Member();
            member.setConversationId(conversationId);
            member.setUserId(id);
            member.setCreateTime(now);
            member.setUpdateTime(now);
            member.setStatus(0);
            member.setPinned(0);
            member.setReadSeq(0L);
            member.setSyncSeq(0L);
            try {
                save(member);
            } catch (DuplicateKeyException ignored) {

            }


        }
    }
}

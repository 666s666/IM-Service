package com.yes.imservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yes.imservice.context.UserContext;
import com.yes.imservice.mapper.MemberMapper;
import com.yes.imservice.proj.entity.Member;
import com.yes.imservice.service.MemberService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    @Override
    public void adds(long[] ids, long conversationId, LocalDateTime now) {
        Long userId = UserContext.getId();
        for(long id : ids){
            Member member = new Member();
            member.setConversationId(conversationId);
            member.setUserId(id);
            member.setCreateTime(now);
            member.setUpdateTime(now);
            save(member);

        }
    }
}

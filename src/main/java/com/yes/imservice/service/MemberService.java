package com.yes.imservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yes.imservice.proj.entity.Member;

import java.time.LocalDateTime;

public interface MemberService extends IService<Member> {
    void adds(long[] ids, long conversationId, LocalDateTime now);
}

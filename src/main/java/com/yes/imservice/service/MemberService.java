package com.yes.imservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yes.imservice.proj.entity.Member;

import java.time.LocalDateTime;
import java.util.List;

public interface MemberService extends IService<Member> {
    void adds(List<Long> ids, long conversationId, LocalDateTime now);
}

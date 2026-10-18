package com.yes.imservice.proj.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yes.imservice.enums.PinnedType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_conversation_member")
public class Member {
    private Long id;
    private Long conversationId;
    private Long UserId;
    private Long syncSeq;
    private Long readSeq;
    private int unreadCount;
    private PinnedType pinned;
    private int status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

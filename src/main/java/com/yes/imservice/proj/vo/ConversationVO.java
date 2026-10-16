package com.yes.imservice.proj.vo;

import com.yes.imservice.proj.entity.Peer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ConversationVO {
    private long conversationId;
    private int type;
    private Peer peer;
    private LocalDateTime createTime;
}

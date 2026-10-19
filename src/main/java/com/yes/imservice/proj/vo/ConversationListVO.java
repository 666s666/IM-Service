package com.yes.imservice.proj.vo;

import com.yes.imservice.proj.entity.LastMessage;
import com.yes.imservice.proj.entity.Peer;
import lombok.Data;

@Data
public class ConversationListVO {
    private long conversationId;
    private int type;
    private Peer peer;
    private LastMessage lastMessage;
    private long unreadCount;
    private int pinned;
    private long lastMsgTime;
}

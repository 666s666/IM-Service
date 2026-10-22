package com.yes.imservice.websocket;

import com.yes.imservice.proj.entity.WsFrame;

public interface PushRetryQueue {
    void track(long userId, long conversationId, long seq, WsFrame frame);

    void ack(long userId, long conversationId, long seq);
}

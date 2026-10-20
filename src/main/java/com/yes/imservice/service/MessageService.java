package com.yes.imservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yes.imservice.proj.dto.MsgSendDTO;
import com.yes.imservice.proj.dto.ReadReportDTO;
import com.yes.imservice.proj.dto.RecvAckDTO;
import com.yes.imservice.proj.entity.Message;
import com.yes.imservice.proj.vo.MessagePageVO;
import com.yes.imservice.proj.vo.ReadVO;
import com.yes.imservice.proj.vo.SessionVO;
import org.springframework.web.socket.WebSocketSession;

import java.util.List;

public interface MessageService extends IService<Message> {
    MessagePageVO pull(Long conversation, Long cursor, String direction, Integer limit);

    void handleSend(WebSocketSession session, Long senderId, MsgSendDTO dto);

    void handleRecAck(Long userId, RecvAckDTO dto);

    List<SessionVO> sessionOf(Long userId);

    ReadVO read(Long conversationId, Long readSeq);

    void handleReadReport(ReadReportDTO dto);
}

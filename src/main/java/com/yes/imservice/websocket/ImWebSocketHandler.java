package com.yes.imservice.websocket;


import com.yes.imservice.enums.CloseCode;
import com.yes.imservice.enums.ErrorCode;
import com.yes.imservice.enums.WsType;
import com.yes.imservice.exception.BizException;
import com.yes.imservice.proj.dto.MsgSendDTO;
import com.yes.imservice.proj.dto.ReadReportDTO;
import com.yes.imservice.proj.dto.RecvAckDTO;
import com.yes.imservice.proj.entity.WsFrame;
import com.yes.imservice.proj.vo.DraftVO;
import com.yes.imservice.proj.vo.SessionVO;
import com.yes.imservice.service.DraftService;
import com.yes.imservice.service.MessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;


@Component
@Slf4j
public class ImWebSocketHandler extends TextWebSocketHandler {
    private final ConnectionRegistry registry;
    private final MessagePusher pusher;
    private final ObjectMapper mapper;
    @Autowired
    MessageService messageService;
    @Autowired
    DraftService draftService;

    public ImWebSocketHandler(ConnectionRegistry registry, MessagePusher pusher, ObjectMapper mapper) {
        this.registry = registry;
        this.pusher = pusher;
        this.mapper = mapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        if (Boolean.TRUE.equals(session.getAttributes().get("authFailed"))) {
            session.close(new CloseStatus(CloseCode.TOKEN_INVALID.getCode(), "token invalid"));
            return;
        }
        Long userId = (Long) session.getAttributes().get("userId");
        registry.register(userId, session);
        log.info("ws建立连接:{},{}", userId, registry.onlineCount());
        ArrayNode sessions = mapper.createArrayNode();
        for (SessionVO s : messageService.sessionOf(userId)) {
            sessions.addObject()
                    .put("conversationId", s.getConversationId())
                    .put("maxSeq", s.getMaxSeq());
        }
        ObjectNode data = mapper.createObjectNode()
                .put("userId", userId)
                .put("serverTime", System.currentTimeMillis());
        data.set("sessions", sessions);
        pusher.pushToSession(session, new WsFrame(WsType.READY.name(), data));

    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        registry.touch(session);
        WsFrame wsFrame;
        try {
            wsFrame = mapper.readValue(message.getPayload(), WsFrame.class);

        } catch (Exception e) {
            sendError(session, ErrorCode.BAD_REQUEST.getCode(), "frame 不是合法 JSON", null);
            return;
        }
        Long userId = (Long) session.getAttributes().get("userId");
        try {
            dispatch(session, userId, wsFrame);

        } catch (BizException e) {
            sendError(session, e.getCode(), e.getMessage(), clientMsgOf(wsFrame));
        } catch (Exception e) {
            log.warn("帧处理异常:{}", wsFrame.getType(), e);
            sendError(session, ErrorCode.INTERNAL_SERVER_ERROR.getCode(), ErrorCode.INTERNAL_SERVER_ERROR.getMessage(), clientMsgOf(wsFrame));

        }
    }

    private void dispatch(WebSocketSession session, Long userId, WsFrame frame) {
        WsType type = WsType.parse(frame.getType());
        if (type == null || type.getDirection() != WsType.Direction.UP) {
            sendError(session, ErrorCode.BAD_REQUEST.getCode(), ErrorCode.BAD_REQUEST.getMessage(), null);
            return;
        }
        if (frame.getData() == null && type != WsType.PING) {
            sendError(session, ErrorCode.BAD_REQUEST.getCode(), ErrorCode.BAD_REQUEST.getMessage(), null);
            return;
        }
        switch (type) {
            case PING -> {
                ObjectNode data = mapper.createObjectNode().put("serverTime", System.currentTimeMillis());
                pusher.pushToSession(session, new WsFrame(WsType.PONG.name(), data));
            }
            case MSG_SEND -> {
                messageService.handleSend(session, userId, parseData(frame, MsgSendDTO.class));
            }

            case MSG_RECV_ACK -> {
                messageService.handleRecAck(userId, parseData(frame, RecvAckDTO.class));
            }
            case READ_REPORT -> {
                messageService.handleReadReport(userId, parseData(frame, ReadReportDTO.class));
            }
            case DRAFT_SYNC -> {
                draftService.handleDraftSync(userId, parseData(frame, DraftVO.class));
            }
            default -> {
                sendError(session, ErrorCode.BAD_REQUEST.getCode(), "未知帧类型" + frame.getType(), null);

            }
        }
    }

    private <T> T parseData(WsFrame frame, Class<T> clazz) {
        try {
            return mapper.treeToValue(frame.getData(), clazz);
        } catch (Exception e) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), ErrorCode.BAD_REQUEST.getMessage());
        }
    }

    private String clientMsgOf(WsFrame frame) {
        if (frame.getData() != null && frame.getData().hasNonNull("clientMsgId")) {
            return frame.getData().get("clientMsgId").asString();
        }
        return null;
    }

    private void sendError(WebSocketSession session, int code, String msg, String ackClientMsgId) {

        ObjectNode data = mapper.createObjectNode().put("code", code).put("message", msg);
        if (ackClientMsgId != null) {
            data.put("ackClientMsgId", ackClientMsgId);
        }
        pusher.pushToSession(session, new WsFrame(WsType.ERROR.toString(), data));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = registry.ownOf(session);
        registry.unregister(session);
        log.info("WS连接关闭 userId:{},code:{}", userId, status);
    }
}

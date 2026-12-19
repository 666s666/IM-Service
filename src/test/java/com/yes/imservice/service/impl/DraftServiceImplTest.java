package com.yes.imservice.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.yes.imservice.enums.WsType;
import com.yes.imservice.proj.dto.SaveDraftDTO;
import com.yes.imservice.proj.entity.Conversation;
import com.yes.imservice.proj.entity.Draft;
import com.yes.imservice.proj.entity.Member;
import com.yes.imservice.proj.entity.WsFrame;
import com.yes.imservice.proj.vo.DraftVO;
import com.yes.imservice.service.ConversationsService;
import com.yes.imservice.service.MemberService;
import com.yes.imservice.websocket.LocalMessagePusher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DraftServiceImplTest {
    private static final long CONVERSATION_ID = 42L;
    private static final long USER_ID = 17L;

    @Mock
    private ConversationsService conversations;
    @Mock
    private MemberService members;
    @Mock
    private LocalMessagePusher pusher;
    @Mock
    private QueryChainWrapper<Member> memberQuery;
    @Mock
    private QueryChainWrapper<Draft> draftQuery;

    private final Draft storedDraft = new Draft();
    private final DraftServiceImpl service = spy(new DraftServiceImpl());

    @BeforeEach
    void setUp() {
        service.conversationService = conversations;
        service.memberService = members;
        service.pusher = pusher;
        service.mapper = new JsonMapper();

        when(conversations.getById(CONVERSATION_ID)).thenReturn(new Conversation());
        when(members.query()).thenReturn(memberQuery);
        when(memberQuery.eq("conversation_id", CONVERSATION_ID)).thenReturn(memberQuery);
        when(memberQuery.eq("user_id", USER_ID)).thenReturn(memberQuery);
        when(memberQuery.eq("status", 0)).thenReturn(memberQuery);
        when(memberQuery.one()).thenReturn(new Member());
        doReturn(draftQuery).when(service).query();
        when(draftQuery.eq("user_id", USER_ID)).thenReturn(draftQuery);
        when(draftQuery.eq("conversation_id", CONVERSATION_ID)).thenReturn(draftQuery);
        when(draftQuery.one()).thenReturn(storedDraft);
        doReturn(true).when(service).updateById(storedDraft);
    }

    @Test
    void httpSaveChecksMembershipAndBroadcastsTheConversationToTheUser() {
        SaveDraftDTO input = new SaveDraftDTO();
        input.setContent("HTTP draft");

        DraftVO saved = service.saveDraft(CONVERSATION_ID, input, USER_ID);

        assertThat(saved.getConversationId()).isEqualTo(CONVERSATION_ID);
        assertThat(saved.getContent()).isEqualTo(input.getContent());
        assertThat(saved.getUpdatedAt()).isPositive();
        assertDraftWasStoredAndBroadcast(input.getContent());
    }

    @Test
    void websocketSyncUsesTheAuthenticatedUserWithoutAnHttpContext() {
        DraftVO input = new DraftVO();
        input.setConversationId(CONVERSATION_ID);
        input.setContent("WebSocket draft");

        service.handleDraftSync(USER_ID, input);

        assertDraftWasStoredAndBroadcast(input.getContent());
    }

    private void assertDraftWasStoredAndBroadcast(String content) {
        verify(memberQuery).eq("conversation_id", CONVERSATION_ID);
        verify(memberQuery).eq("user_id", USER_ID);
        verify(memberQuery).eq("status", 0);
        assertThat(storedDraft.getContent()).isEqualTo(content);

        ArgumentCaptor<WsFrame> message = ArgumentCaptor.forClass(WsFrame.class);
        verify(pusher).pushToUser(eq(USER_ID), message.capture());
        assertThat(message.getValue().getType()).isEqualTo(WsType.DRAFT_SYNC.name());
        assertThat(message.getValue().getData().get("conversationId").asLong()).isEqualTo(CONVERSATION_ID);
        assertThat(message.getValue().getData().get("content").asText()).isEqualTo(content);
    }
}

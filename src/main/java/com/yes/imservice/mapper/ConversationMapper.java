package com.yes.imservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yes.imservice.proj.entity.Conversation;
import com.yes.imservice.proj.entity.ConversationRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ConversationMapper extends BaseMapper<Conversation> {
    @Select("""
            SELECT c.id conversation_id,c.type type,c.conv_key conv_key,
                   c.last_msg_id last_msg_id,c.last_msg_seq last_msg_seq,
                   c.last_msg_summary last_msg_summary,c.last_msg_time last_msg_time,
                   m.pinned pinned,GREATEST(COALESCE(c.last_msg_seq,0)-COALESCE(m.read_seq,0),0) unread_count
            from t_conversation c join t_conversation_member m on m.conversation_id = c.id 
            where m.user_id = #{userId} and m.status = 0
            order by m.pinned desc,c.last_msg_time desc
            """)
    IPage<ConversationRow> selectConversationPage(Page<ConversationRow> page, @Param("userId") long userId);
}

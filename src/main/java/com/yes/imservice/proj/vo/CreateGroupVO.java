package com.yes.imservice.proj.vo;

import com.yes.imservice.proj.entity.GroupMember;
import lombok.Data;

import java.util.List;

@Data
public class CreateGroupVO {
    private long groupId;
    private long conversationId;
    private String name;
    private long ownerId;
    private List<GroupMember> members;
}

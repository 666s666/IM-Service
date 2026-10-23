package com.yes.imservice.proj.entity;

import lombok.Data;

@Data
public class GroupMember {
    private long userId;
    private String nickname;
    private int role;
}

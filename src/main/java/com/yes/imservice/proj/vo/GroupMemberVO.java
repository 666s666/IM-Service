package com.yes.imservice.proj.vo;

import lombok.Data;

@Data
public class GroupMemberVO {
    private long userId;
    private String nickname;
    private String avatar;
    private int role;
    private long joinTime;

}

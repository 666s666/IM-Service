package com.yes.imservice.proj.dto;

import lombok.Data;

@Data
public class CreateGroupDTO {
    private String name;
    private long[] memberIds;
}

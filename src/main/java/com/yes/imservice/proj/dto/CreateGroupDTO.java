package com.yes.imservice.proj.dto;

import lombok.Data;

import java.util.List;

@Data
public class CreateGroupDTO {
    private String name;
    private List<Long> memberIds;
}

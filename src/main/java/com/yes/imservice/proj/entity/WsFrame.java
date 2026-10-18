package com.yes.imservice.proj.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tools.jackson.databind.node.ObjectNode;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WsFrame {
    private String type;
    private ObjectNode data;
}

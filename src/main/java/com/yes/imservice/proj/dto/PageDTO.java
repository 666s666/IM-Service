package com.yes.imservice.proj.dto;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.bind.DefaultValue;

@Data
public class PageDTO {
    private String keyword;

    private Integer page = 1;
    private Integer pageSize = 20;
}

package com.yes.imservice.proj.result;

import com.yes.imservice.proj.entity.UserInfo;
import lombok.Data;

import java.util.List;

@Data
public class PageResult {
    private long total;
    private List<UserInfo> list;
}

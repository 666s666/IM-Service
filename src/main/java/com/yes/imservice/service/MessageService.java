package com.yes.imservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yes.imservice.proj.entity.Message;
import com.yes.imservice.proj.vo.MessagePageVO;

public interface MessageService extends IService<Message> {
    MessagePageVO pull(Long conversation, Long cursor, String direction, Integer limit);
}

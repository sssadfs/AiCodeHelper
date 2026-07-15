package org.sdau.aicodehelper.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.sdau.aicodehelper.entity.MessageEntity;
import org.sdau.aicodehelper.mapper.MessageMapper;
import org.springframework.stereotype.Service;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, MessageEntity> implements MessageService {

}

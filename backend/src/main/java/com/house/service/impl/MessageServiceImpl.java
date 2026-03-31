package com.house.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.house.dao.entity.Message;
import com.house.dao.mapper.MessageMapper;
import com.house.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageMapper messageMapper;

    @Override
    public void sendMessage(Long receiverId, Integer type, String title, String content, Long relatedId, String relatedType) {
        Message message = new Message();
        message.setSenderId(0L); // 0 表示系统/业务触发，无具体发送用户
        message.setReceiverId(receiverId);
        message.setMessageType(type);
        message.setTitle(title);
        message.setContent(content);
        message.setRelatedId(relatedId);
        message.setRelatedType(relatedType);
        message.setIsRead(0);
        message.setCreateTime(LocalDateTime.now());
        messageMapper.insert(message);
    }

    @Override
    public IPage<Message> listMessages(Long userId, Integer isRead, int pageNo, int pageSize) {
        Page<Message> page = new Page<>(pageNo, pageSize);
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Message> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Message>()
                        .eq(Message::getReceiverId, userId)
                        .orderByDesc(Message::getCreateTime);
        if (isRead != null) {
            wrapper.eq(Message::getIsRead, isRead);
        }
        return messageMapper.selectPage(page, wrapper);
    }

    @Override
    public void markAsRead(Long messageId, Long userId) {
        Message message = messageMapper.selectById(messageId);
        if (message == null || !message.getReceiverId().equals(userId)) {
            return;
        }
        message.setIsRead(1);
        messageMapper.updateById(message);
    }

    @Override
    public void deleteMessage(Long messageId, Long userId) {
        Message message = messageMapper.selectById(messageId);
        if (message == null || !message.getReceiverId().equals(userId)) {
            return;
        }
        messageMapper.deleteById(messageId);
    }

    @Override
    public long countUnread(Long userId) {
        if (userId == null) return 0;
        Long count = messageMapper.selectCount(Wrappers.<Message>lambdaQuery()
                .eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, 0));
        return count == null ? 0 : count;
    }

    @Override
    public void markAllAsRead(Long userId) {
        if (userId == null) return;
        messageMapper.update(null, Wrappers.<Message>lambdaUpdate()
                .eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, 0)
                .set(Message::getIsRead, 1));
    }
}


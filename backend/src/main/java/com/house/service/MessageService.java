package com.house.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.house.dao.entity.Message;

public interface MessageService {

    void sendMessage(Long receiverId, Integer type, String title, String content, Long relatedId, String relatedType);

    IPage<Message> listMessages(Long userId, Integer isRead, int pageNo, int pageSize);

    void markAsRead(Long messageId, Long userId);

    void deleteMessage(Long messageId, Long userId);

    long countUnread(Long userId);

    void markAllAsRead(Long userId);
}


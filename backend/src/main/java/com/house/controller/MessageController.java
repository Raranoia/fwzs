package com.house.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.house.common.response.ApiResponse;
import com.house.dao.entity.Message;
import com.house.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping
    public ApiResponse<IPage<Message>> list(@RequestParam(required = false) Integer isRead,
                                            @RequestParam(defaultValue = "1") int pageNo,
                                            @RequestParam(defaultValue = "10") int pageSize,
                                            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        IPage<Message> page = messageService.listMessages(userId, isRead, pageNo, pageSize);
        return ApiResponse.success(page);
    }

    @PostMapping("/{id}/read")
    public ApiResponse<Void> markRead(@PathVariable Long id,
                                      HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        messageService.markAsRead(id, userId);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id,
                                    HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        messageService.deleteMessage(id, userId);
        return ApiResponse.success();
    }

    @GetMapping("/unread-count")
    public ApiResponse<Long> unreadCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        return ApiResponse.success(messageService.countUnread(userId));
    }

    @PostMapping("/read-all")
    public ApiResponse<Void> readAll(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        messageService.markAllAsRead(userId);
        return ApiResponse.success();
    }
}


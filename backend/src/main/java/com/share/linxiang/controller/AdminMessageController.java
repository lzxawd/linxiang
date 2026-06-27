package com.share.linxiang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.share.linxiang.common.Result;
import com.share.linxiang.entity.Message;
import com.share.linxiang.entity.User;
import com.share.linxiang.mapper.MessageMapper;
import com.share.linxiang.mapper.UserMapper;
import com.share.linxiang.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/message")
@RequiredArgsConstructor
public class AdminMessageController {

    private final MessageMapper messageMapper;
    private final MessageService messageService;
    private final UserMapper userMapper;

    @GetMapping
    public Result<IPage<Message>> getMessageList(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        Page<Message> pageParam = new Page<>(page, size);
        return Result.success(messageMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Message>().orderByDesc(Message::getCreateTime)));
    }

    @PostMapping
    public Result<Void> sendSystemNotice(@RequestBody Map<String, Object> body) {
        String title = (String) body.get("title");
        String content = (String) body.get("content");
        // 发送给所有用户
        java.util.List<User> users = userMapper.selectList(null);
        for (User user : users) {
            messageService.sendMessage(user.getId(), title, content, 3, null);
        }
        return Result.success(null);
    }
}

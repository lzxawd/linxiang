package com.share.linxiang.service;

import com.share.linxiang.entity.User;
import java.util.Map;

public interface UserService {
    Map<String, Object> register(String username, String password, String nickname, String phone);
    Map<String, Object> login(String username, String password);
    User getCurrentUser(Long userId);
    void updateInfo(Long userId, String nickname, String avatar, String phone);
    void updatePassword(Long userId, String oldPassword, String newPassword);
}

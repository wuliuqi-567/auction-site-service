package com.auction.service;

import com.auction.dto.LoginDTO;
import com.auction.dto.RegisterDTO;
import com.auction.entity.User;
import java.util.Map;

public interface UserService {
    Map<String, Object> login(LoginDTO dto);
    void register(RegisterDTO dto);
    User getUserById(Long id);
    void updateUser(User user);
    void resetAdminPassword();
}

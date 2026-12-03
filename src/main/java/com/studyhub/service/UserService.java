package com.studyhub.service;

import com.studyhub.dto.LoginDTO;
import com.studyhub.dto.RegisterDTO;
import com.studyhub.entity.User;
import com.studyhub.vo.UserVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface UserService {
    void register(RegisterDTO registerDTO);
    User findByUsername(String username);

    String login(LoginDTO loginDTO);
    void updateAvatarKey(Integer userId, String avatarKey);

    String updateAvatar(Integer userId, MultipartFile file) throws IOException;

    UserVO getUserInfo(Integer userId);
}

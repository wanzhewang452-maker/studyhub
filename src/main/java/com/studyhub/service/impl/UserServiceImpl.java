package com.studyhub.service.impl;

import com.studyhub.dto.LoginDTO;
import com.studyhub.entity.User;
import com.studyhub.dto.RegisterDTO;
import com.studyhub.exception.BusinessException;
import com.studyhub.mapper.UserMapper;
import com.studyhub.service.UserService;
import com.studyhub.service.OssService;
import com.studyhub.utils.JwtUtil;
import com.studyhub.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.studyhub.service.OssService;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
@Slf4j
@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private OssService ossService;

    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    public String login(LoginDTO loginDTO) {
//        查询数据库找到对应的用户判断是否存在；判断密码是否正确
        User user = userMapper.findByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(401, "密码错误");
        }
        UserVO userVO = new UserVO(user.getId(), user.getUsername(), user.getAge(), user.getAvatarKey());
        return jwtUtil.generateToken(user.getId(), user.getUsername());
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        //检查用户名是否存在
        if (userMapper.findByUsername(registerDTO.getUsername()) != null) {
            throw new BusinessException(409, "用户名已存在");
        }
        if (registerDTO.getPassword().getBytes(StandardCharsets.UTF_8).length > 72){
            throw new BusinessException(400, "密码长度不能超过72个字符");
        }
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setAge(registerDTO.getAge());
        String hashPassword = passwordEncoder.encode(registerDTO.getPassword());
        user.setPasswordHash(hashPassword);
        try {
            int rows = userMapper.register(user);
            if (rows != 1) {
                throw new BusinessException(500, "注册失败");
            }
        } catch (DuplicateKeyException e) {
            throw new BusinessException(409, "用户名已经存在，注册失败");
        }
    }

    @Override
    public void updateAvatarKey(Integer userId, String avatarKey) {
        if (avatarKey == null || avatarKey.isBlank()){
            throw new BusinessException(400, "头像地址不能为空");
        }
        int rows = userMapper.updateAvatarKey(userId, avatarKey);
        if (rows != 1) {
            throw new BusinessException(404, "用户不存在，头像更新失败");
        }
    }


    @Override
    public String updateAvatar(Integer userId, MultipartFile file)
            throws IOException {

        // 1. 查询当前用户，获取旧头像 Key
        User user = userMapper.getUserInfo(userId);

        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        String oldKey = user.getAvatarKey();

        // 2. 上传新头像
        String newKey = ossService.uploadFile(file);

        // 3. 更新数据库
        try {
            updateAvatarKey(userId, newKey);
        } catch (RuntimeException e) {

            // 数据库更新失败，删除刚上传的新图片
            try {
                ossService.deleteFile(newKey);
            } catch (RuntimeException cleanupException) {
                e.addSuppressed(cleanupException);
            }

            throw e;
        }

        // 4. 数据库更新成功后，删除旧头像
        if (oldKey != null && !oldKey.isBlank()) {
            try {
                ossService.deleteFile(oldKey);
            } catch (RuntimeException e) {
                // 删除失败不影响本次头像更新结果
                log.warn("旧头像删除失败，key={}", oldKey, e);
            }
        }

        return newKey;
    }

    @Override
    public UserVO getUserInfo(Integer userId) {

        // 1. 查询用户
        User user = userMapper.getUserInfo(userId);

        // 2. 判断用户是否存在
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        // 3. 获取头像临时 URL
        String avatarUrl = null;

        if (user.getAvatarKey() != null
                && !user.getAvatarKey().isBlank()) {

            avatarUrl = ossService.generateDownloadUrl(
                    user.getAvatarKey()
            );
        }
        // 4. 封装 VO
        return new UserVO(
                user.getId(),
                user.getUsername(),
                user.getAge(),
                avatarUrl
        );
    }
}

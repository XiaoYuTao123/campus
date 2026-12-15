package com.compus.compusplatform.module1_user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.compus.compusplatform.common.JwtUtil;
import com.compus.compusplatform.common.Result;
import com.compus.compusplatform.module1_user.dto.ChangePasswordDTO;
import com.compus.compusplatform.module1_user.dto.UpdateUserDTO;
import com.compus.compusplatform.module1_user.dao.UserDAO;
import com.compus.compusplatform.module1_user.entity.User;
import com.compus.compusplatform.module1_user.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class UserController {
    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final UserDAO userDAO;
    private final PasswordEncoder passwordEncoder;

    @Value("${file.upload-path}")
    private String uploadPath;

    public UserController(UserService userService, JwtUtil jwtUtil, UserDAO userDAO, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.userDAO = userDAO;
        this.passwordEncoder = passwordEncoder;
    }

    public record UserSaveRequest(
            @NotBlank(message = "姓名不能为空")
            @Size(max = 50, message = "姓名不能超过50个字符")
            String name,

            @NotBlank(message = "邮箱不能为空")
            @Email(message = "邮箱格式不正确")
            @Size(max = 100, message = "邮箱不能超过100个字符")
            String email
    ) {
    }

    public record UserView(Long id, String name, String email) {
        public static UserView from(User user) {
            return new UserView(user.getId(), user.getNickname(), user.getEmail());
        }
    }

    @GetMapping("/users")
    public List<UserView> listUsers() {
        return userDAO.selectList(new LambdaQueryWrapper<User>().orderByAsc(User::getId))
                .stream().map(UserView::from).toList();
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserView> getUser(@PathVariable Long id) {
        User user = userDAO.selectById(id);
        return user == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(UserView.from(user));
    }

    @PostMapping("/users")
    public ResponseEntity<UserView> createUser(@Valid @RequestBody UserSaveRequest request) {
        User user = new User();
        user.setAccount("lab_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        user.setNickname(request.name());
        user.setEmail(request.email());
        user.setRole("student");
        user.setStatus(1);
        userDAO.insert(user);
        return ResponseEntity.created(URI.create("/api/users/" + user.getId()))
                .body(UserView.from(user));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserView> updateUser(@PathVariable Long id, @Valid @RequestBody UserSaveRequest request) {
        User user = userDAO.selectById(id);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        user.setNickname(request.name());
        user.setEmail(request.email());
        userDAO.updateById(user);
        return ResponseEntity.ok(UserView.from(user));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        return userDAO.deleteById(id) > 0
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/user/profile")
    public Result<User> profile(@RequestHeader("Authorization") String auth) {
        Long userId = jwtUtil.getUserId(auth.substring(7));
        return Result.ok(userService.getById(userId));
    }

    @PutMapping("/user/profile")
    public Result<User> updateProfile(@RequestHeader("Authorization") String auth, @Valid @RequestBody UpdateUserDTO dto) {
        Long userId = jwtUtil.getUserId(auth.substring(7));
        User updates = new User();
        updates.setNickname(dto.getNickname());
        updates.setAvatar(dto.getAvatar());
        updates.setPhone(dto.getPhone());
        updates.setEmail(dto.getEmail());
        return Result.ok(userService.updateInfo(userId, updates));
    }

    @PutMapping("/user/password")
    public Result<?> changePassword(@RequestHeader("Authorization") String auth, @Valid @RequestBody ChangePasswordDTO dto) {
        Long userId = jwtUtil.getUserId(auth.substring(7));
        userService.changePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        return Result.ok();
    }

    @PostMapping("/user/avatar")
    public Result<String> uploadAvatar(@RequestHeader("Authorization") String auth, @RequestParam("file") MultipartFile file) throws IOException {
        Long userId = jwtUtil.getUserId(auth.substring(7));
        String ext = file.getOriginalFilename();
        ext = ext != null && ext.contains(".") ? ext.substring(ext.lastIndexOf(".")) : ".png";
        String filename = "avatar_" + userId + "_" + UUID.randomUUID().toString().substring(0, 8) + ext;
        File dir = new File(uploadPath);
        if (!dir.exists()) dir.mkdirs();
        file.transferTo(new File(dir, filename));
        String url = "/uploads/" + filename;
        User updates = new User();
        updates.setAvatar(url);
        userService.updateInfo(userId, updates);
        return Result.ok(url);
    }
}

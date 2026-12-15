package com.compus.compusplatform.module1_user.controller;

import com.compus.compusplatform.common.JwtUtil;
import com.compus.compusplatform.module1_user.dao.UserDAO;
import com.compus.compusplatform.module1_user.entity.User;
import com.compus.compusplatform.module1_user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserControllerCrudTest {

    @Test
    void createUsesGeneratedId() {
        UserDAO dao = mock(UserDAO.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(encoder.encode(anyString())).thenReturn("password-hash");
        doAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(7L);
            return 1;
        }).when(dao).insert(any(User.class));

        UserController controller = new UserController(
                mock(UserService.class),
                mock(JwtUtil.class),
                dao,
                encoder
        );

        var result = controller.createUser(new UserController.UserSaveRequest(
                "Alice",
                "alice@example.com"
        ));

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(7L, result.getBody().id());
        assertEquals("Alice", result.getBody().name());
    }

    @Test
    void missingUserReturns404() {
        UserDAO dao = mock(UserDAO.class);
        when(dao.selectById(9L)).thenReturn(null);

        UserController controller = new UserController(
                mock(UserService.class),
                mock(JwtUtil.class),
                dao,
                mock(PasswordEncoder.class)
        );

        assertEquals(HttpStatus.NOT_FOUND, controller.getUser(9L).getStatusCode());
    }
}

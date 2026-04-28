package ru.ssau.web;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;
import ru.ssau.web.config.SecurityConfig;
import ru.ssau.web.controllers.AuthController;
import ru.ssau.web.controllers.EntryController;
import ru.ssau.web.controllers.MoodHistoryController;
import ru.ssau.web.controllers.UserController;
import ru.ssau.web.service.EntryServiceImpl;
import ru.ssau.web.service.MoodHistoryServiceImpl;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WebApplicationTests {

    @Test
    void webApplicationShouldHaveSpringBootAnnotation() {
        assertNotNull(WebApplication.class.getAnnotation(SpringBootApplication.class));
    }

    @Test
    void mainMethodShouldBePresentAndPublic() throws NoSuchMethodException {
        Method mainMethod = WebApplication.class.getDeclaredMethod("main", String[].class);

        assertAll(
                () -> assertNotNull(mainMethod),
                () -> assertTrue(Modifier.isPublic(mainMethod.getModifiers())),
                () -> assertEquals(void.class, mainMethod.getReturnType())
        );
    }

    @Test
    void mainControllersShouldBeRestControllers() {
        assertAll(
                () -> assertNotNull(AuthController.class.getAnnotation(RestController.class)),
                () -> assertNotNull(EntryController.class.getAnnotation(RestController.class)),
                () -> assertNotNull(MoodHistoryController.class.getAnnotation(RestController.class)),
                () -> assertNotNull(UserController.class.getAnnotation(RestController.class))
        );
    }

    @Test
    void mainServicesAndSecurityConfigShouldBeAvailable() {
        assertAll(
                () -> assertNotNull(EntryServiceImpl.class.getAnnotation(Service.class)),
                () -> assertNotNull(MoodHistoryServiceImpl.class.getAnnotation(Service.class)),
                () -> assertNotNull(SecurityConfig.class)
        );
    }
}

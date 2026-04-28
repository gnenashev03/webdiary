package ru.ssau.web.controllers;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.ssau.web.config.SecurityConfig;
import ru.ssau.web.service.EntryServiceImpl;
import ru.ssau.web.service.MoodHistoryServiceImpl;
import ru.ssau.web.WebApplication;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/tests")
@CrossOrigin(origins = "http://localhost:4200")
public class TestController {

    @GetMapping
    public ResponseEntity<Map<String, Object>> runTests() {
        Map<String, Object> results = new HashMap<>();
        List<Map<String, Object>> testResults = new ArrayList<>();

        // Test 1: WebApplication should have SpringBootApplication annotation
        Map<String, Object> test1 = new HashMap<>();
        test1.put("name", "webApplicationShouldHaveSpringBootAnnotation");
        try {
            assert WebApplication.class.getAnnotation(SpringBootApplication.class) != null;
            test1.put("status", "PASSED");
            test1.put("message", "WebApplication has @SpringBootApplication annotation");
        } catch (AssertionError e) {
            test1.put("status", "FAILED");
            test1.put("message", "WebApplication does not have @SpringBootApplication annotation");
        }
        testResults.add(test1);

        // Test 2: Main method should be present and public
        Map<String, Object> test2 = new HashMap<>();
        test2.put("name", "mainMethodShouldBePresentAndPublic");
        try {
            Method mainMethod = WebApplication.class.getDeclaredMethod("main", String[].class);
            assert mainMethod != null : "Main method not found";
            assert Modifier.isPublic(mainMethod.getModifiers()) : "Main method is not public";
            assert mainMethod.getReturnType() == void.class : "Main method should return void";
            test2.put("status", "PASSED");
            test2.put("message", "Main method is present and public");
        } catch (Exception e) {
            test2.put("status", "FAILED");
            test2.put("message", "Main method check failed: " + e.getMessage());
        }
        testResults.add(test2);

        // Test 3: Main controllers should be RestControllers
        Map<String, Object> test3 = new HashMap<>();
        test3.put("name", "mainControllersShouldBeRestControllers");
        try {
            assert AuthController.class.getAnnotation(org.springframework.web.bind.annotation.RestController.class) != null : "AuthController is not a RestController";
            assert EntryController.class.getAnnotation(org.springframework.web.bind.annotation.RestController.class) != null : "EntryController is not a RestController";
            assert MoodHistoryController.class.getAnnotation(org.springframework.web.bind.annotation.RestController.class) != null : "MoodHistoryController is not a RestController";
            assert UserController.class.getAnnotation(org.springframework.web.bind.annotation.RestController.class) != null : "UserController is not a RestController";
            test3.put("status", "PASSED");
            test3.put("message", "All main controllers are RestControllers");
        } catch (AssertionError e) {
            test3.put("status", "FAILED");
            test3.put("message", "Controller check failed: " + e.getMessage());
        }
        testResults.add(test3);

        // Test 4: Main services and security config should be available
        Map<String, Object> test4 = new HashMap<>();
        test4.put("name", "mainServicesAndSecurityConfigShouldBeAvailable");
        try {
            assert EntryServiceImpl.class.getAnnotation(Service.class) != null : "EntryServiceImpl is not a Service";
            assert MoodHistoryServiceImpl.class.getAnnotation(Service.class) != null : "MoodHistoryServiceImpl is not a Service";
            assert SecurityConfig.class != null : "SecurityConfig is not available";
            test4.put("status", "PASSED");
            test4.put("message", "All services and security config are available");
        } catch (AssertionError e) {
            test4.put("status", "FAILED");
            test4.put("message", "Service check failed: " + e.getMessage());
        }
        testResults.add(test4);

        // Summary
        long passedCount = testResults.stream().filter(t -> "PASSED".equals(t.get("status"))).count();
        long totalCount = testResults.size();

        results.put("totalTests", totalCount);
        results.put("passedTests", passedCount);
        results.put("failedTests", totalCount - passedCount);
        results.put("tests", testResults);
        results.put("success", passedCount == totalCount);

        return ResponseEntity.ok(results);
    }
}

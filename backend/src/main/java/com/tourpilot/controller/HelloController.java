package com.tourpilot.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.tourpilot.dto.HelloResponse;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
public class HelloController {
    @GetMapping("/api/hello")
    public HelloResponse hello(
            @RequestParam(defaultValue = "游客") String name
    ) {
        return new HelloResponse(
                "Tourpilot",
                "%s,欢迎使用Tourpilot旅行社智能管理系统!".formatted(name)
        );
    }
}

package com.example.swimlog.common;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** 화면 경로를 새로고침해도 React router가 처리하도록 index.html로 넘긴다. */
@Controller
class SpaForwardController {

    @GetMapping({"/sessions/new", "/sessions/{id:\\d+}"})
    String forward() {
        return "forward:/index.html";
    }
}

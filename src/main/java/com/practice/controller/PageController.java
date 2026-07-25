package com.practice.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/client1")
    public String client1() {
        return "client1";
    }

    @GetMapping("/client2")
    public String client2() {
        return "client2";
    }
}

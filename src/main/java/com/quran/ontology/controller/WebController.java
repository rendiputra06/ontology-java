package com.quran.ontology.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {
    
    @GetMapping("/")
    public String index() {
        return "index";
    }
    
    @GetMapping("/browse")
    public String browse() {
        return "browse";
    }
    
    @GetMapping("/search")
    public String search() {
        return "search";
    }
}

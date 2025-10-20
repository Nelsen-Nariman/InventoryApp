package com.example.inventoryapp.controller;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@Slf4j
@RestController
@RequestMapping("/richard")
public class HelloWorldController {

    @GetMapping("/testHelloWorld")
    public ResponseEntity<String> helloWorldTest() {
        log.info("#schoolList - Fetching school list start with name: {}");
        return ResponseEntity.ok("Hello World!");
    }
}

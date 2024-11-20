package org.tse.info11.controllers;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public String returnHelloWorld() {
        return "Hello, World !";
    }

}

package com.example.helloworld;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController("/")
public class HelloWorldController {
    private final HelloWorldService helloWorldService;

    public HelloWorldController(HelloWorldService service) {
        this.helloWorldService = service;
    }

    @GetMapping("/hello")
    public String hello() {
        return helloWorldService.greet();
    }

    @GetMapping("/hello/{name}")
    public String helloByName(@PathVariable String name) {
        return helloWorldService.greetByName(name);
    }

    @PostMapping("/hello")
    public String helloPost(@RequestBody HelloRequest request) {
        return helloWorldService.greetPost(request.name());
    }

    @PutMapping("/hello/{name}")
    public String helloPut(@PathVariable String name, @RequestBody HelloRequest request) {
        return helloWorldService.greetPut(name, request.name());
    }

    @PatchMapping("/hello/{name}")
    public String helloPatch(@PathVariable String name, @RequestBody HelloRequest request) {
        return helloWorldService.greetPatch(name, request.name());
    }

    @DeleteMapping("/hello/{name}")
    public String helloDelete(@PathVariable String name) {
        return helloWorldService.greetDelete(name);
    }

    public record HelloRequest(String name) {}
}

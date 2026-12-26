package com.example.helloworld;

import org.springframework.stereotype.Service;

@Service
public class HelloWorldService {
    public String greet() {
        return "Hello, World!";
    }

    public String greetByName(String name) {
        return "Hello, " + name + "!";
    }

    public String greetPost(String name) {
        return "Created greeting for " + name + " with POST!";
    }

    public String greetPut(String name, String replacementName) {
        return "Replaced " + name + " with " + replacementName + " using PUT!";
    }

    public String greetPatch(String name, String updatedName) {
        return "Updated " + name + " to " + updatedName + " using PATCH!";
    }

    public String greetDelete(String name) {
        return "Deleted greeting for " + name + " with DELETE!";
    }
}

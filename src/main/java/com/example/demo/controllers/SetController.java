package com.example.demo.controllers;

import com.example.demo.dto.set.SetDetailsResponse;
import com.example.demo.services.SetService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/set")
@RequiredArgsConstructor
public class SetController {
    private final SetService setService;

    @GetMapping("/{setName}")
    public SetDetailsResponse getSet(@PathVariable String setName) {
        return setService.findByName(setName);
    }

    // Some catalogue names contain a slash or semicolon, which cannot safely be a path segment.
    @GetMapping
    public SetDetailsResponse getSetByName(@RequestParam String name) {
        return setService.findByName(name);
    }
}

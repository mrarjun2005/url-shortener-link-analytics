package com.example.demo.controller;

import com.example.demo.service.UrlService;
import org.springframework.web.bind.annotation.RestController;
import com.example.demo.entity.Url;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@RestController
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }
    @PostMapping("/shorten")
    public Url shortenUrl(@RequestBody String originalUrl) {
        return urlService.shortenUrl(originalUrl);
    }
    @GetMapping("/{shortCode}")
    public void redirect(@PathVariable String shortCode,
                         HttpServletResponse response) throws IOException {

        String originalUrl = urlService.getOriginalUrl(shortCode);

        response.sendRedirect(originalUrl);
    }
    @GetMapping("/stats/{shortCode}")
    public Url getUrlStats(@PathVariable String shortCode) {

        return urlService.getUrlStats(shortCode);
    }
}
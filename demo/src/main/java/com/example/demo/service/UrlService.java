package com.example.demo.service;

import com.example.demo.entity.Url;
import com.example.demo.repository.UrlRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.security.SecureRandom;

@Service
public class UrlService {

    private static final String ALPHABET =
            "abcdefghijklmnopqrstuvwxyz0123456789";

    private final SecureRandom random = new SecureRandom();

    private final UrlRepository urlRepository;

    // Constructor Injection
    public UrlService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    // 1. Generate a random six-character short code
    private String generateShortCode() {

        StringBuilder code = new StringBuilder();

        for (int i = 0; i < 6; i++) {

            int index = random.nextInt(ALPHABET.length());

            code.append(ALPHABET.charAt(index));
        }

        return code.toString();
    }

    // 2. Check for duplicate short codes
    private String generateUniqueShortCode() {

        String shortCode;

        do {
            shortCode = generateShortCode();

        } while (urlRepository.existsByShortCode(shortCode));

        return shortCode;
    }

    private void validateUrl(String originalUrl) {

        try {
            URI uri = URI.create(originalUrl);

            String scheme = uri.getScheme();

            if (uri.getHost() == null ||
                    !("http".equalsIgnoreCase(scheme) ||
                            "https".equalsIgnoreCase(scheme))) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid URL");
            }

        } catch (IllegalArgumentException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid URL");
        }
    }

    // 3. Save the original URL and short code
    public Url shortenUrl(String originalUrl) {

        validateUrl(originalUrl);

        String shortCode = generateUniqueShortCode();

        Url url = new Url(originalUrl, shortCode);

        return urlRepository.save(url);
    }

    @Transactional
    public String getOriginalUrl(String shortCode) {

        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "URL not found"));

        urlRepository.incrementClicks(url.getId());

        return url.getOriginalUrl();
    }

    public Url getUrlStats(String shortCode) {

        return urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "URL not found"));
    }

}

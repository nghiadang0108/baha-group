package com.bahagroup.ads.controller;

import com.bahagroup.ads.model.SuggestionResult;
import com.bahagroup.ads.service.SuggestionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/suggestions")
public class SuggestionController {

    private final SuggestionService suggestionService;

    public SuggestionController(SuggestionService suggestionService) {
        this.suggestionService = suggestionService;
    }

    public record SuggestionRequest(
            String productName,
            String productDescription,
            String location,
            String objective
    ) {}

    @PostMapping
    public Map<String, Object> generate(@RequestBody SuggestionRequest req) {
        SuggestionResult result = suggestionService.generate(
                req.productName(),
                req.productDescription(),
                req.location(),
                req.objective()
        );
        return Map.of("ok", true, "suggestion", result);
    }
}

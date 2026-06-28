package com.eikb.qap.service;

import com.eikb.qap.config.AppProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TextChunker {
    private final AppProperties properties;

    public TextChunker(AppProperties properties) {
        this.properties = properties;
    }

    public List<String> split(String rawText) {
        String text = rawText.replaceAll("\\s+", " ").trim();
        if (text.isBlank()) {
            return List.of();
        }
        int chunkSize = Math.max(200, properties.getRag().getChunkSize());
        int overlap = Math.min(properties.getRag().getChunkOverlap(), chunkSize / 2);
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + chunkSize, text.length());
            chunks.add(text.substring(start, end));
            if (end == text.length()) {
                break;
            }
            start = Math.max(0, end - overlap);
        }
        return chunks;
    }
}

package com.eikb.qap.service;

import com.eikb.qap.config.AppProperties;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TextChunkerTest {
    @Test
    void splitTextWithOverlap() {
        AppProperties properties = new AppProperties();
        properties.getRag().setChunkSize(200);
        properties.getRag().setChunkOverlap(40);
        TextChunker chunker = new TextChunker(properties);

        String text = "a".repeat(450);
        List<String> chunks = chunker.split(text);

        assertThat(chunks).hasSize(3);
        assertThat(chunks.get(0)).hasSize(200);
        assertThat(chunks.get(1)).hasSize(200);
        assertThat(chunks.get(2)).hasSize(130);
    }
}

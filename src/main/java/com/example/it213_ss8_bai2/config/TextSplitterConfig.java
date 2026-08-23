package com.example.it213_ss8_bai2.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.document.Document;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class TextSplitterConfig {

    @Bean
    public TokenTextSplitter tokenTextSplitter() {
        return TokenTextSplitter.builder()
                .withChunkSize(500)
                .withMinChunkSizeChars(200)
                .withMinChunkLengthToEmbed(50)
                .withMaxNumChunks(10000)
                .withKeepSeparator(true)
                .build();
    }

    @Bean
    public TextSplitter headerBasedTextSplitter() {
        return new TextSplitter() {
            @Override
            protected List<String> splitText(String text) {
                List<String> chunks = new ArrayList<>();
                String[] parts = text.split("(?m)^#{1,6}\\s+");
                for (String part : parts) {
                    if (part != null && !part.trim().isEmpty()) {
                        chunks.add(part.trim());
                    }
                }
                return chunks;
            }
        };
    }
}

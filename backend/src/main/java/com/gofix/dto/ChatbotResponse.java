package com.gofix.dto;

import java.util.List;

public record ChatbotResponse(
        String reply,
        String intent,
        List<String> suggestions,
        ChatbotContext context
) {
}

package com.ecommerce.support.dto;

import java.time.LocalDateTime;

public record ReplyResponse(String authorName, boolean fromSupport, String message, LocalDateTime createdAt) {
}

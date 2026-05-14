package br.com.dwnl.dto;

import java.time.OffsetDateTime;

public record CardDetailsDTO(long id, String title, String description, boolean blocked, OffsetDateTime blockedAt, String blockReason, int blocksAmount, long columnId, String columnName) {
}

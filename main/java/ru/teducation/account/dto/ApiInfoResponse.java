package ru.teducation.account.dto;

public record ApiInfoResponse(
        String service,
        String description,
        String status,
        String apiVersion
) {
}

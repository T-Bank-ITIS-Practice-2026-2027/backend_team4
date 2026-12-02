package ru.teducation.account.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.teducation.account.dto.ApiInfoResponse;
import ru.teducation.account.service.ApiInfoService;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Сервис", description = "Проверка доступности и базовая информация о backend")
public class ApiInfoController {
    private final ApiInfoService apiInfoService;

    public ApiInfoController(ApiInfoService apiInfoService) {
        this.apiInfoService = apiInfoService;
    }

    @GetMapping("/info")
    @Operation(summary = "Получить информацию о backend")
    public ApiInfoResponse getInfo() {
        return apiInfoService.getInfo();
    }
}

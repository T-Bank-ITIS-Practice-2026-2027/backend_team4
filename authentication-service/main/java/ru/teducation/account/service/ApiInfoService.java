package ru.teducation.account.service;

import org.springframework.stereotype.Service;
import ru.teducation.account.dto.ApiInfoResponse;

@Service
public class ApiInfoService {
    public ApiInfoResponse getInfo() {
        return new ApiInfoResponse(
                "account-service",
                "Единый аккаунт и кабинет экосистемы Т-Образования",
                "Работает",
                "v1"
        );
    }
}

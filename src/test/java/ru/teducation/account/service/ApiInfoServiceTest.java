package ru.teducation.account.service;

import org.junit.jupiter.api.Test;
import ru.teducation.account.dto.ApiInfoResponse;

import static org.assertj.core.api.Assertions.assertThat;

class ApiInfoServiceTest {
    private final ApiInfoService service = new ApiInfoService();

    @Test
    void shouldReturnServiceMetadata() {
        ApiInfoResponse result = service.getInfo();

        assertThat(result.service()).isEqualTo("account-service");
        assertThat(result.description()).contains("Единый аккаунт");
        assertThat(result.status()).isEqualTo("Работает");
        assertThat(result.apiVersion()).isEqualTo("v1");
    }
}

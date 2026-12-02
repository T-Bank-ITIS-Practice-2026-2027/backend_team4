package ru.teducation.account.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Единый аккаунт и кабинет — API",
                version = "v1",
                description = "Черновой API команды 4. Межкомандные решения по контрактам требуют согласования."
        )
)
public class OpenApiConfig {
}

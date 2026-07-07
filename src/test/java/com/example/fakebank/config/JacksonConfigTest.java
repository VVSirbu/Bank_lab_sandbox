package com.example.fakebank.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.fakebank.dto.CardPaymentRequest;
import com.example.fakebank.dto.CreateAccountRequest;
import com.example.fakebank.dto.CreateCardRequest;
import com.example.fakebank.dto.LoginRequest;
import com.example.fakebank.dto.MoneyOperationRequest;
import com.example.fakebank.dto.RegisterRequest;
import com.example.fakebank.dto.TransferRequest;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

class JacksonConfigTest {

    private final ObjectMapper objectMapper = configuredObjectMapper();

    @Test
    void rejectsNumericValuesForStringFields() {
        assertThatThrownBy(() -> objectMapper.readValue(
                """
                        {
                          "username": 222,
                          "password": "abc123"
                        }
                        """,
                RegisterRequest.class
        )).isInstanceOf(JsonMappingException.class);
    }

    @Test
    void rejectsNumericPasswordForLogin() {
        assertMappingFails(
                """
                        {
                          "username": "set",
                          "password": 123456
                        }
                        """,
                LoginRequest.class
        );
    }

    @Test
    void rejectsNumericCurrencyForCreateAccount() {
        assertMappingFails(
                """
                        {
                          "currency": 0
                        }
                        """,
                CreateAccountRequest.class
        );
    }

    @Test
    void rejectsStringAmountForMoneyOperations() {
        assertMappingFails(
                """
                        {
                          "amount": "100"
                        }
                        """,
                MoneyOperationRequest.class
        );
    }

    @Test
    void rejectsStringNumbersForTransfer() {
        assertMappingFails(
                """
                        {
                          "fromAccountId": "3",
                          "toAccountId": "4",
                          "amount": "50"
                        }
                        """,
                TransferRequest.class
        );
    }

    @Test
    void rejectsStringAccountIdForCreateCard() {
        assertMappingFails(
                """
                        {
                          "accountId": "2"
                        }
                        """,
                CreateCardRequest.class
        );
    }

    @Test
    void rejectsInvalidTypesForCardPayment() {
        assertMappingFails(
                """
                        {
                          "amount": "50",
                          "merchant": 1
                        }
                        """,
                CardPaymentRequest.class
        );
    }

    @Test
    void acceptsStringValuesForStringFields() throws Exception {
        RegisterRequest request = objectMapper.readValue(
                """
                        {
                          "username": "test",
                          "password": "abc123"
                        }
                        """,
                RegisterRequest.class
        );

        assertThat(request.username()).isEqualTo("test");
        assertThat(request.password()).isEqualTo("abc123");
    }

    private static ObjectMapper configuredObjectMapper() {
        Jackson2ObjectMapperBuilder builder = new Jackson2ObjectMapperBuilder();
        new JacksonConfig().strictTextualFields().customize(builder);
        return builder.build();
    }

    private <T> void assertMappingFails(String json, Class<T> targetType) {
        assertThatThrownBy(() -> objectMapper.readValue(json, targetType))
                .isInstanceOf(JsonMappingException.class);
    }
}

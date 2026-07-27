package dev.kang.rabbitlab.transfer.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.kang.rabbitlab.transfer.application.TransferApplicationService;
import dev.kang.rabbitlab.transfer.domain.TransferStatus;
import dev.kang.rabbitlab.transfer.infra.TransferRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@WebMvcTest(TransferController.class)
class TransferControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    TransferApplicationService service;

    @MockitoBean
    TransferRepository repository;

    @Test
    void acceptsValidTransferRequest() throws Exception {
        when(service.create(any())).thenReturn(new TransferResponse(UUID.fromString("11111111-1111-1111-1111-111111111111"), TransferStatus.PENDING));

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sourceAccountId": "33333333-3333-3333-3333-333333333333",
                                  "destinationAccountId": "44444444-4444-4444-4444-444444444444",
                                  "amount": 125.50,
                                  "currency": "USD"
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }
}

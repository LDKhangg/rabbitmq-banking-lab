package dev.kang.rabbitlab.transfer.api;

import jakarta.validation.Valid;
import dev.kang.rabbitlab.transfer.application.TransferApplicationService;
import dev.kang.rabbitlab.transfer.domain.TransferStatus;
import dev.kang.rabbitlab.transfer.infra.TransferRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final TransferApplicationService service;
    private final TransferRepository repository;

    public TransferController(TransferApplicationService service, TransferRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> create(@Valid @RequestBody CreateTransferRequest request) {
        return ResponseEntity.accepted().body(service.create(request));
    }

    @GetMapping("/{transferId}")
    public ResponseEntity<TransferResponse> get(@PathVariable UUID transferId) {
        return repository.findById(transferId)
                .map(transfer -> ResponseEntity.ok(new TransferResponse(transfer.transferId(), transfer.status())))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

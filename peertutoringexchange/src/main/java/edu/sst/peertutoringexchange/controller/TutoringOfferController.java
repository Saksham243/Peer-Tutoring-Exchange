package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/listings")
@Validated
public class TutoringOfferController {

    private final TutoringOfferService service;

    public TutoringOfferController(TutoringOfferService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TutoringOfferResponse> create(
            @Valid @RequestBody TutoringOfferCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<TutoringOfferPageResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @jakarta.validation.constraints.Max(100) int size) {
        return ResponseEntity.ok(service.findAll(page, size));
    }

    @GetMapping("/search")
    public ResponseEntity<TutoringOfferPageResponse> searchByTag(
            @RequestParam @NotBlank String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @jakarta.validation.constraints.Max(100) int size) {
        return ResponseEntity.ok(service.searchByTag(tag, page, size));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<TutoringOfferPageResponse> findByOwnerId(
            @PathVariable @Min(1) Long ownerId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @jakarta.validation.constraints.Max(100) int size) {
        return ResponseEntity.ok(service.findByOwnerId(ownerId, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TutoringOfferResponse> findById(
            @PathVariable @Min(1) Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TutoringOfferResponse> replace(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody TutoringOfferReplaceRequest request) {
        return ResponseEntity.ok(service.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TutoringOfferResponse> patch(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody TutoringOfferPatchRequest request) {
        return ResponseEntity.ok(service.patch(id, request));
    }
}

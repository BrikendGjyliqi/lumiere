package com.lumiere.api.pos;

import com.lumiere.api.auth.AuthenticatedUser;
import com.lumiere.api.pos.dto.CompleteSaleRequest;
import com.lumiere.api.pos.dto.HoldSaleRequest;
import com.lumiere.api.pos.dto.PosProductSummary;
import com.lumiere.api.pos.dto.ReceiptResponse;
import com.lumiere.api.pos.dto.RefundSaleRequest;
import com.lumiere.api.pos.dto.SaleResponse;
import com.lumiere.api.pos.dto.VoidSaleRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

// ADMIN-only for now, on purpose: this project only has ADMIN/CUSTOMER roles today. If a
// dedicated CASHIER role is added later, swapping this class-level @PreAuthorize (or adding a
// second one per method) is additive — nothing here needs restructuring for that.
@RestController
@RequestMapping("/api/pos")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class PosController {

    private final PosService posService;
    private final ReceiptPdfService receiptPdfService;

    @GetMapping("/products/search")
    public List<PosProductSummary> searchProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String barcode
    ) {
        return posService.searchProducts(q, barcode);
    }

    @PostMapping("/sales")
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResponse completeSale(@Valid @RequestBody CompleteSaleRequest request, @AuthenticationPrincipal AuthenticatedUser principal) {
        return posService.completeSale(principal.id(), request);
    }

    @PostMapping("/sales/hold")
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResponse holdSale(@Valid @RequestBody HoldSaleRequest request, @AuthenticationPrincipal AuthenticatedUser principal) {
        return posService.holdSale(principal.id(), request);
    }

    @GetMapping("/sales/held")
    public List<SaleResponse> listHeld() {
        return posService.listHeld();
    }

    @PostMapping("/sales/{id}/resume")
    public SaleResponse resumeSale(@PathVariable UUID id) {
        return posService.getHeldSale(id);
    }

    @PostMapping("/sales/{id}/void")
    public SaleResponse voidSale(@PathVariable UUID id, @RequestBody(required = false) VoidSaleRequest request, @AuthenticationPrincipal AuthenticatedUser principal) {
        String reason = request == null ? null : request.reason();
        return posService.voidSale(id, principal.id(), reason);
    }

    @PostMapping("/sales/{id}/refund")
    public SaleResponse refundSale(@PathVariable UUID id, @Valid @RequestBody RefundSaleRequest request, @AuthenticationPrincipal AuthenticatedUser principal) {
        return posService.refund(id, principal.id(), request);
    }

    @GetMapping("/sales/{id}")
    public SaleResponse getSale(@PathVariable UUID id) {
        return posService.getSale(id);
    }

    @GetMapping("/sales/{id}/receipt")
    public ReceiptResponse getReceipt(@PathVariable UUID id) {
        return posService.getReceipt(id);
    }

    @GetMapping("/sales/{id}/receipt.pdf")
    public ResponseEntity<byte[]> getReceiptPdf(@PathVariable UUID id) {
        ReceiptResponse receipt = posService.getReceipt(id);
        byte[] pdf = receiptPdfService.generate(receipt);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + receipt.saleNumber() + ".pdf\"")
                .body(pdf);
    }
}

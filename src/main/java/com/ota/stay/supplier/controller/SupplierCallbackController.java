package com.ota.stay.supplier.controller;

import com.ota.stay.common.dto.ApiResponse;
import com.ota.stay.supplier.dto.common.SupplierCallbackPayload;
import com.ota.stay.supplier.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
public class SupplierCallbackController {
    private final SupplierService supplierService;

    @PostMapping("/{supplierType}/callback")
    public ApiResponse<Void> handleCallback(
            @PathVariable String supplierType,
            @RequestBody SupplierCallbackPayload payload) {
        supplierService.handleCallback(supplierType, payload);
        return ApiResponse.ok();
    }
}

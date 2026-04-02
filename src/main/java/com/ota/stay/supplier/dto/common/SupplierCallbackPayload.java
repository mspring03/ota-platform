package com.ota.stay.supplier.dto.common;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class SupplierCallbackPayload {
    private String eventType;
    private String externalId;
    private String name;
    private String address;
    private String type;
    private String description;

    public enum EventType {
        CREATED, UPDATED, DELETED
    }
}

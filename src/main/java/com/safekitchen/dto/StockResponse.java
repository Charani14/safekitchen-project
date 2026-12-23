package com.safekitchen.dto;

import com.safekitchen.model.StockItem;
import lombok.Data;

import java.time.LocalDate;

// JSON shape of a stock item for REST API (no password is sent)
@Data
public class StockResponse {

    private Long id;
    private String name;
    private String type;
    private Integer quantity;
    private String unit;
    private LocalDate expiryDate;
    private boolean expired;
    private boolean expiringSoon;
    private String addedBy;

    // Copy values from entity into this response object
    public static StockResponse from(StockItem s) {
        StockResponse r = new StockResponse();
        r.setId(s.getId());
        r.setName(s.getName());
        r.setType(s.getType().name());
        r.setQuantity(s.getQuantity());
        r.setUnit(s.getUnit());
        r.setExpiryDate(s.getExpiryDate());
        r.setExpired(s.isExpired());
        r.setExpiringSoon(s.isExpiringSoon());
        r.setAddedBy(s.getAddedBy().getName());
        return r;
    }
}

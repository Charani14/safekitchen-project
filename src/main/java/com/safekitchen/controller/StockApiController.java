package com.safekitchen.controller;

import com.safekitchen.dto.StockForm;
import com.safekitchen.dto.StockResponse;
import com.safekitchen.model.User;
import com.safekitchen.service.StockService;
import com.safekitchen.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// REST API for StockItem: GET, GET by id, POST, PUT, DELETE
// Send header: Authorization: Bearer <token>
@RestController
@RequestMapping("/api/stocks")
public class StockApiController {

    private final StockService stockService;
    private final UserService userService;

    // Spring gives us the services
    public StockApiController(StockService stockService, UserService userService) {
        this.stockService = stockService;
        this.userService = userService;
    }

    // GET /api/stocks -> all stock of my hotel
    @GetMapping
    public List<StockResponse> list(Authentication auth) {
        User me = userService.findByEmail(auth.getName());
        return stockService.listForHotel(me.getHotel(), null, null).stream()
                .map(StockResponse::from)
                .toList();
    }

    // GET /api/stocks/{id} -> one item
    @GetMapping("/{id}")
    public StockResponse get(Authentication auth, @PathVariable Long id) {
        User me = userService.findByEmail(auth.getName());
        return StockResponse.from(stockService.find(id, me.getHotel()));
    }

    // POST /api/stocks -> add item (body is JSON)
    @PostMapping
    public ResponseEntity<StockResponse> create(Authentication auth,
                                                @Valid @RequestBody StockForm form) {
        User me = userService.findByEmail(auth.getName());
        var saved = stockService.create(form, me);
        return ResponseEntity.status(HttpStatus.CREATED).body(StockResponse.from(saved));
    }

    // PUT /api/stocks/{id} -> update item
    @PutMapping("/{id}")
    public StockResponse update(Authentication auth, @PathVariable Long id,
                                @Valid @RequestBody StockForm form) {
        User me = userService.findByEmail(auth.getName());
        stockService.update(id, form, me);
        return StockResponse.from(stockService.find(id, me.getHotel()));
    }

    // DELETE /api/stocks/{id} -> remove item
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable Long id) {
        User me = userService.findByEmail(auth.getName());
        stockService.delete(id, me);
        return ResponseEntity.noContent().build();
    }
}

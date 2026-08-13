package com.semicolon.restaurant.controller;

import com.semicolon.restaurant.dto.MenuItemDtos.MenuItemRequest;
import com.semicolon.restaurant.dto.MenuItemDtos.MenuItemResponse;
import com.semicolon.restaurant.service.MenuItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class MenuItemController {

    private final MenuItemService menuItemService;

    @PostMapping
    public ResponseEntity<MenuItemResponse> create(@Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menuItemService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<MenuItemResponse>> findAll(
            @RequestParam(name = "onlyAvailable", defaultValue = "false") boolean onlyAvailable) {
        return ResponseEntity.ok(menuItemService.findAll(onlyAvailable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MenuItemResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(menuItemService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MenuItemResponse> update(@PathVariable Long id, @Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.ok(menuItemService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        menuItemService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/availability")
    public ResponseEntity<MenuItemResponse> setAvailability(@PathVariable Long id, @RequestParam boolean available) {
        return ResponseEntity.ok(menuItemService.setAvailability(id, available));
    }
}

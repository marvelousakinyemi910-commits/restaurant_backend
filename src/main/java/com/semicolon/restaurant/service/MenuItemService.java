package com.semicolon.restaurant.service;

import com.semicolon.restaurant.dto.MenuItemDtos.MenuItemRequest;
import com.semicolon.restaurant.dto.MenuItemDtos.MenuItemResponse;
import com.semicolon.restaurant.entity.MenuItem;
import com.semicolon.restaurant.exception.ResourceNotFoundException;
import com.semicolon.restaurant.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;

    @Transactional
    public MenuItemResponse create(MenuItemRequest request) {
        MenuItem item = MenuItem.builder()
                .name(request.getName())
                .description(request.getDescription())
                .category(request.getCategory())
                .price(request.getPrice())
                .available(request.getAvailable() != null ? request.getAvailable() : true)
                .imageUrl(request.getImageUrl())
                .build();
        return toResponse(menuItemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> findAll(boolean onlyAvailable) {
        List<MenuItem> items = onlyAvailable
                ? menuItemRepository.findByAvailableTrue()
                : menuItemRepository.findAll();
        return items.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MenuItemResponse findById(Long id) {
        return toResponse(getMenuItemOrThrow(id));
    }

    @Transactional
    public MenuItemResponse update(Long id, MenuItemRequest request) {
        MenuItem item = getMenuItemOrThrow(id);
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setCategory(request.getCategory());
        item.setPrice(request.getPrice());
        if (request.getAvailable() != null) {
            item.setAvailable(request.getAvailable());
        }
        item.setImageUrl(request.getImageUrl());
        return toResponse(menuItemRepository.save(item));
    }

    @Transactional
    public void delete(Long id) {
        MenuItem item = getMenuItemOrThrow(id);
        menuItemRepository.delete(item);
    }

    @Transactional
    public MenuItemResponse setAvailability(Long id, boolean available) {
        MenuItem item = getMenuItemOrThrow(id);
        item.setAvailable(available);
        return toResponse(menuItemRepository.save(item));
    }

    public MenuItem getMenuItemOrThrow(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));
    }

    private MenuItemResponse toResponse(MenuItem item) {
        return MenuItemResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .description(item.getDescription())
                .category(item.getCategory())
                .price(item.getPrice())
                .available(item.getAvailable())
                .imageUrl(item.getImageUrl())
                .createdAt(item.getCreatedAt())
                .build();
    }
}

package com.semicolon.restaurant.service;

import com.semicolon.restaurant.dto.OrderDtos.*;
import com.semicolon.restaurant.entity.*;
import com.semicolon.restaurant.exception.BadRequestException;
import com.semicolon.restaurant.exception.ResourceNotFoundException;
import com.semicolon.restaurant.messaging.OrderEventProducer;
import com.semicolon.restaurant.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final BranchService branchService;
    private final MenuItemService menuItemService;
    private final OrderEventProducer orderEventProducer;

    /**
     * Creates an order transactionally: validates the branch is active,
     * validates every menu item is active, computes line subtotals and the
     * order total, and persists the order together with its items.
     */
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Branch branch = branchService.getBranchOrThrow(request.getBranchId());
        if (branch.getStatus() != BranchStatus.ACTIVE) {
            throw new BadRequestException("Branch '" + branch.getName() + "' is not active and cannot accept orders");
        }

        Order order = Order.builder()
                .customerId(request.getCustomerId())
                .branch(branch)
                .orderType(request.getOrderType())
                .status(OrderStatus.RECEIVED)
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.getItems()) {
            MenuItem menuItem = menuItemService.getMenuItemOrThrow(itemReq.getMenuItemId());
            if (!Boolean.TRUE.equals(menuItem.getAvailable())) {
                throw new BadRequestException("Menu item '" + menuItem.getName() + "' is not available");
            }

            BigDecimal subtotal = menuItem.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            OrderItem orderItem = OrderItem.builder()
                    .menuItem(menuItem)
                    .quantity(itemReq.getQuantity())
                    .unitPrice(menuItem.getPrice())
                    .subtotal(subtotal)
                    .build();

            order.addItem(orderItem);
            total = total.add(subtotal);
        }

        order.setTotalAmount(total);

        // Record the initial state so status history has a complete trail from RECEIVED onward.
        OrderStatusUpdate initialUpdate = OrderStatusUpdate.builder()
                .order(order)
                .previousStatus(OrderStatus.RECEIVED)
                .newStatus(OrderStatus.RECEIVED)
                .updatedBy("system")
                .build();
        order.getStatusHistory().add(initialUpdate);

        Order saved = orderRepository.save(order);

        // NOTE: publishing inside the same transaction is simple but not fully safe -
        // if the transaction rolls back after this line, the event has already gone out.
        // Fine for this stage; swap for a transactional outbox if that matters later.
        orderEventProducer.publishOrderCreated(saved);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll(Long branchId, OrderStatus status) {
        List<Order> orders;
        if (branchId != null && status != null) {
            orders = orderRepository.findByBranch_IdAndStatus(branchId, status);
        } else if (branchId != null) {
            orders = orderRepository.findByBranch_Id(branchId);
        } else if (status != null) {
            orders = orderRepository.findByStatus(status);
        } else {
            orders = orderRepository.findAll();
        }
        return orders.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        return toResponse(getOrderOrThrow(id));
    }

    /**
     * Validates and applies a status transition according to the order lifecycle:
     * RECEIVED -> PREPARING -> READY -> (PICKED_UP for DELIVERY | SERVED for DINE_IN).
     * Every transition is recorded in the order's status history.
     */
    @Transactional
    public OrderResponse updateStatus(Long id, StatusUpdateRequest request) {
        Order order = getOrderOrThrow(id);
        OrderStatus current = order.getStatus();
        OrderStatus target = request.getStatus();

        if (!current.canTransitionTo(target, order.getOrderType())) {
            throw new BadRequestException(
                    "Invalid status transition: " + current + " -> " + target
                            + " for order type " + order.getOrderType());
        }

        OrderStatusUpdate update = OrderStatusUpdate.builder()
                .order(order)
                .previousStatus(current)
                .newStatus(target)
                .updatedBy(request.getUpdatedBy() != null ? request.getUpdatedBy() : "system")
                .timestamp(LocalDateTime.now())
                .build();

        order.setStatus(target);
        order.getStatusHistory().add(update);

        Order saved = orderRepository.save(order);
        orderEventProducer.publishOrderStatusUpdated(saved, update);

        return toResponse(saved);
    }

    public Order getOrderOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> OrderItemResponse.builder()
                        .id(item.getId())
                        .menuItemId(item.getMenuItem().getId())
                        .menuItemName(item.getMenuItem().getName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .subtotal(item.getSubtotal())
                        .build())
                .toList();

        return OrderResponse.builder()
                .id(order.getId())
                .customerId(order.getCustomerId())
                .branchId(order.getBranch().getId())
                .branchName(order.getBranch().getName())
                .orderType(order.getOrderType())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .items(itemResponses)
                .createdAt(order.getCreatedAt())
                .build();
    }
}

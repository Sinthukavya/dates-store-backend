package com.example.DatesStore.service;

import com.example.DatesStore.entity.Customer;
import com.example.DatesStore.entity.OrderHeader;
import com.example.DatesStore.entity.OrderItem;
import com.example.DatesStore.entity.Product;
import com.example.DatesStore.repository.OrderRepository;
import com.example.DatesStore.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;
    private static final BigDecimal SHIPPING_CHARGE = BigDecimal.valueOf(50);


    public OrderService(OrderRepository orderRepo, ProductRepository productRepo) {
        this.orderRepo = orderRepo;
        this.productRepo = productRepo;
    }

    @Transactional
    public OrderHeader placeOrder(Customer customer, List<OrderItemRequest> itemsReq, String address) {

        OrderHeader order = new OrderHeader();
        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PLACED");
        order.setAddress(address);

        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest req : itemsReq) {

            Product p = productRepo.findById(req.getProductId())
                    .orElseThrow(() ->
                            new RuntimeException("Product not found: " + req.getProductId()));

            OrderItem item = new OrderItem();
            item.setProduct(p);
            item.setQuantity(req.getQuantity());
            item.setWeight(req.getWeight());
            item.setOrder(order);

            // Weight multiplier
            BigDecimal multiplier;
            switch (req.getWeight()) {
                case "500g":
                    multiplier = BigDecimal.valueOf(2);
                    break;
                case "1kg":
                    multiplier = BigDecimal.valueOf(4);
                    break;
                default: // 250g
                    multiplier = BigDecimal.ONE;
            }

            // ✅ FIXED: use `p`, not `product`
            BigDecimal itemPrice = p.getPrice()
                    .multiply(multiplier)
                    .multiply(BigDecimal.valueOf(req.getQuantity()));

            item.setPrice(itemPrice);

            items.add(item);

            // ✅ FIXED: total includes weight + quantity
            total = total.add(itemPrice);
        }

        // ✅ Set shipping charge
        order.setShippingCharge(SHIPPING_CHARGE);

// ✅ Add shipping to total
        BigDecimal grandTotal = total.add(SHIPPING_CHARGE);

// ✅ Save correct total
        order.setTotalAmount(grandTotal);

        order.setItems(items);

        return orderRepo.save(order);

    }

    public List<OrderHeader> getOrdersForCustomer(Long customerId) {
        return orderRepo.findByCustomerId(customerId);
    }

    public List<OrderHeader> getAllOrders() {
        return orderRepo.findAll();
    }

    public OrderHeader markDelivered(Long orderId) {
        OrderHeader o = orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        o.setStatus("DELIVERED");
        return orderRepo.save(o);
    }

    // DTO
    public static class OrderItemRequest {
        private Long productId;
        private Integer quantity;
        private String weight; // 250g, 500g, 1kg

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }

        public String getWeight() { return weight; }
        public void setWeight(String weight) { this.weight = weight; }
    }
}

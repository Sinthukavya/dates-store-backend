package com.example.DatesStore.controller;

import com.example.DatesStore.entity.Customer;
import com.example.DatesStore.entity.OrderHeader;
import com.example.DatesStore.service.CustomerService;
import com.example.DatesStore.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;
    private final CustomerService customerService;

    public OrderController(OrderService orderService, CustomerService customerService) {
        this.orderService = orderService;
        this.customerService = customerService;
    }

    // Place order: client passes customerId and items
    @PostMapping
    public OrderHeader placeOrder(@RequestBody PlaceOrderRequest req) {
        Customer c = customerService.getById(req.getCustomerId());
        if (c == null) throw new RuntimeException("Customer not found");
        return orderService.placeOrder(c, req.getItems(), req.getAddress());
    }

    // customer order history
    @GetMapping("/customer/{customerId}")
    public List<OrderHeader> getOrdersForCustomer(@PathVariable Long customerId) {
        return orderService.getOrdersForCustomer(customerId);
    }

    @GetMapping("/my-orders")
    public List<OrderHeader> getMyOrders(HttpSession session) {
        Customer user = (Customer) session.getAttribute("user");
        if (user == null) throw new RuntimeException("Not logged in");
        return orderService.getOrdersForCustomer(user.getId());
    }


    // admin: get all orders
    @GetMapping("/admin/all")
    public List<OrderHeader> getAllOrders(){
        return orderService.getAllOrders();
    }

    // admin: mark delivered
    @PutMapping("/admin/{orderId}/deliver")
    public OrderHeader markDelivered(@PathVariable Long orderId) {
        return orderService.markDelivered(orderId);
    }

    public static class PlaceOrderRequest {
        private Long customerId;
        private String address;
        private List<OrderService.OrderItemRequest> items;
        // getters/setters
        public PlaceOrderRequest() {}
        public Long getCustomerId(){return customerId;} public void setCustomerId(Long id){this.customerId=id;}
        public String getAddress() {
            return address;
        }
        public void setAddress(String address) {
            this.address = address;
        }
        public List<OrderService.OrderItemRequest> getItems(){
            return items;
        } public void setItems(List<OrderService.OrderItemRequest> items){
            this.items=items;
        }
    }
}

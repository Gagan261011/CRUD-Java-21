package com.example.oms.service;

import com.example.oms.entity.Customer;
import com.example.oms.entity.Order;
import com.example.oms.entity.OrderItem;
import com.example.oms.entity.Product;
import com.example.oms.exception.ResourceNotFoundException;
import com.example.oms.repository.CustomerRepository;
import com.example.oms.repository.OrderRepository;
import com.example.oms.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    @Transactional
    public Order placeOrder(Long customerId, Map<Long, Integer> productQuantities) {
        log.info("Placing order for customer: {}", customerId);
        
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Order order = new Order();
        order.setCustomer(customer);
        order.setStatus("NEW");
        
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : productQuantities.entrySet()) {
            Product product = productRepository.findById(entry.getKey())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + entry.getKey()));
            
            if (product.getStockQuantity() < entry.getValue()) {
                throw new IllegalStateException("Insufficient stock for product: " + product.getName());
            }

            // Deduct stock
            product.setStockQuantity(product.getStockQuantity() - entry.getValue());
            productRepository.save(product);

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(entry.getValue());
            item.setPrice(product.getPrice());
            
            order.addItem(item);
            total = total.add(product.getPrice().multiply(new BigDecimal(entry.getValue())));
        }

        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, String status) {
        log.info("Updating status for order {} to {}", orderId, status);
        Order order = getOrderById(orderId);
        // Add valid transition logic here if needed
        order.setStatus(status);
        return orderRepository.save(order);
    }

    public List<Order> getHighValueOrders(BigDecimal amount) {
        return orderRepository.findHighValueOrders(amount);
    }
}

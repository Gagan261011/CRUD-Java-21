package com.example.oms.endpoint;

import com.example.oms.entity.Order;
import com.example.oms.service.OrderService;
import com.example.oms.soap.gen.ObjectFactory;
import com.example.oms.soap.gen.OrderItemDto;
import com.example.oms.soap.gen.PlaceOrderRequest;
import com.example.oms.soap.gen.PlaceOrderResponse;
import com.example.oms.soap.gen.UpdateOrderStatusRequest;
import com.example.oms.soap.gen.UpdateOrderStatusResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import java.util.HashMap;
import java.util.Map;

@Endpoint
@RequiredArgsConstructor
public class OrderSoapEndpoint {

    private static final String NAMESPACE_URI = "http://example.com/oms/soap/gen";

    private final OrderService orderService;
    
    // We can't auto-inject ObjectFactory easily, so simple instantiation or bean definition works
    private final ObjectFactory objectFactory = new ObjectFactory();

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "placeOrderRequest")
    @ResponsePayload
    public PlaceOrderResponse placeOrder(@RequestPayload PlaceOrderRequest request) {
        Map<Long, Integer> items = new HashMap<>();
        for (OrderItemDto item : request.getItems()) {
            items.put(item.getProductId(), item.getQuantity());
        }

        Order order = orderService.placeOrder(request.getCustomerId(), items);

        PlaceOrderResponse response = objectFactory.createPlaceOrderResponse();
        response.setOrderId(order.getId());
        response.setStatus(order.getStatus());
        response.setTotalAmount(order.getTotalAmount());

        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "updateOrderStatusRequest")
    @ResponsePayload
    public UpdateOrderStatusResponse updateStatus(@RequestPayload UpdateOrderStatusRequest request) {
        Order order = orderService.updateOrderStatus(request.getOrderId(), request.getStatus());
        
        UpdateOrderStatusResponse response = objectFactory.createUpdateOrderStatusResponse();
        response.setOrderId(order.getId());
        response.setSuccess(true);
        response.setMessage("Status updated successfully");
        
        return response;
    }
}

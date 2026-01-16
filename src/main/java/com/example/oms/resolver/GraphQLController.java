package com.example.oms.resolver;

import com.example.oms.entity.Customer;
import com.example.oms.entity.Product;
import com.example.oms.service.CustomerService;
import com.example.oms.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class GraphQLController {

    private final CustomerService customerService;
    private final ProductService productService;

    @QueryMapping
    public Customer customer(@Argument Long id) {
        return customerService.getCustomerById(id);
    }

    @QueryMapping
    public List<Product> searchProducts(@Argument String name) {
        return productService.searchProducts(name);
    }

    @MutationMapping
    public Integer bulkUpdatePrice(@Argument Float percentage) {
        return productService.bulkUpdatePrices(BigDecimal.valueOf(percentage));
    }
}

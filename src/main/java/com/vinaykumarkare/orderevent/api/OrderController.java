package com.vinaykumarkare.orderevent.api;
import com.vinaykumarkare.orderevent.domain.Order;
import com.vinaykumarkare.orderevent.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
@RestController @RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;
    public OrderController(OrderService service){this.service=service;}
    public record CreateOrderRequest(@NotBlank String customerId,@NotBlank String itemCode,
                                     @Min(1) int quantity,@DecimalMin("0.01") BigDecimal amount) {}
    public record OrderResponse(UUID id,String customerId,String itemCode,int quantity,
                                BigDecimal amount,String status,Instant createdAt) {
        static OrderResponse from(Order o){return new OrderResponse(o.getId(),o.getCustomerId(),o.getItemCode(),
                o.getQuantity(),o.getAmount(),o.getStatus(),o.getCreatedAt());}
    }
    @PostMapping
    public ResponseEntity<OrderResponse> create(@RequestHeader("Idempotency-Key") String key,
                                                @Valid @RequestBody CreateOrderRequest request){
        Order order = service.create(key,request.customerId(),request.itemCode(),request.quantity(),request.amount());
        return ResponseEntity.status(HttpStatus.CREATED).body(OrderResponse.from(order));
    }
    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable UUID id){ return OrderResponse.from(service.get(id)); }
}

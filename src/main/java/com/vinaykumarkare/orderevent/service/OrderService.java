package com.vinaykumarkare.orderevent.service;
import com.vinaykumarkare.orderevent.domain.*;
import com.vinaykumarkare.orderevent.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal; import java.time.Duration; import java.time.Instant; import java.util.UUID;
@Service
public class OrderService {
    private final OrderRepository orders;
    private final KafkaTemplate<String, OrderCreatedEvent> kafka;
    private final StringRedisTemplate redis;
    private final String topic;
    public OrderService(OrderRepository orders, KafkaTemplate<String, OrderCreatedEvent> kafka,
                        StringRedisTemplate redis, @Value("${app.topics.order-created}") String topic){
        this.orders=orders; this.kafka=kafka; this.redis=redis; this.topic=topic;
    }
    @Transactional
    public Order create(String key,String customerId,String itemCode,int quantity,BigDecimal amount){
        return orders.findByIdempotencyKey(key).orElseGet(() -> {
            Order order = orders.save(new Order(key,customerId,itemCode,quantity,amount));
            OrderCreatedEvent event = new OrderCreatedEvent(UUID.randomUUID().toString(), order.getId(),
                    customerId,itemCode,quantity,amount,Instant.now());
            kafka.send(topic, order.getId().toString(), event);
            redis.opsForValue().set(cacheKey(order.getId()), order.getStatus(), Duration.ofMinutes(10));
            return order;
        });
    }
    @Transactional(readOnly=true)
    public Order get(UUID id){
        return orders.findById(id).orElseThrow(() -> new IllegalArgumentException("Order not found: "+id));
    }
    private String cacheKey(UUID id){ return "order:"+id+":status"; }
}

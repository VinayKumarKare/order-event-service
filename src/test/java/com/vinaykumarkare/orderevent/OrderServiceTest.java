package com.vinaykumarkare.orderevent;
import com.vinaykumarkare.orderevent.domain.*;
import com.vinaykumarkare.orderevent.repository.OrderRepository;
import com.vinaykumarkare.orderevent.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.*;
import org.springframework.kafka.core.KafkaTemplate;
import java.math.BigDecimal; import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class OrderServiceTest {
    @Test void duplicateIdempotencyKeyReturnsExistingOrder(){
        OrderRepository repo = mock(OrderRepository.class);
        KafkaTemplate kafka = mock(KafkaTemplate.class);
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        Order existing = new Order("key-1","C1","SKU-1",1,BigDecimal.TEN);
        when(repo.findByIdempotencyKey("key-1")).thenReturn(Optional.of(existing));
        OrderService service = new OrderService(repo,kafka,redis,"order-created");
        assertSame(existing, service.create("key-1","C1","SKU-1",1,BigDecimal.TEN));
        verifyNoInteractions(kafka);
    }
}

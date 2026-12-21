package com.vinaykumarkare.orderevent;
import com.vinaykumarkare.orderevent.domain.OrderCreatedEvent;
import com.vinaykumarkare.orderevent.kafka.OrderEventConsumer;
import com.vinaykumarkare.orderevent.repository.ProcessedEventRepository;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
import static org.mockito.Mockito.*;
class OrderEventConsumerTest {
    @Test void duplicateEventIsIgnored(){
        ProcessedEventRepository repo = mock(ProcessedEventRepository.class);
        when(repo.existsById("evt-1")).thenReturn(true);
        OrderCreatedEvent event = new OrderCreatedEvent("evt-1",UUID.randomUUID(),"C1","SKU-1",1,BigDecimal.TEN,Instant.now());
        new OrderEventConsumer(repo).consume(event);
        verify(repo,never()).save(any());
    }
}

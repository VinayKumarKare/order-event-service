package com.vinaykumarkare.orderevent.kafka;
import com.vinaykumarkare.orderevent.domain.*;
import com.vinaykumarkare.orderevent.repository.ProcessedEventRepository;
import org.slf4j.*;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component
public class OrderEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);
    private final ProcessedEventRepository processed;
    public OrderEventConsumer(ProcessedEventRepository processed){this.processed=processed;}
    @KafkaListener(topics="${app.topics.order-created}", groupId="order-event-service")
    @Transactional
    public void consume(OrderCreatedEvent event){
        if(processed.existsById(event.eventId())){
            log.info("Duplicate event ignored: {}", event.eventId());
            return;
        }
        processed.save(new ProcessedEvent(event.eventId()));
        log.info("Processed order-created event {} for order {}", event.eventId(), event.orderId());
    }
}

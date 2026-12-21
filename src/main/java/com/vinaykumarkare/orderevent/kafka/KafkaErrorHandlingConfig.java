package com.vinaykumarkare.orderevent.kafka;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.*;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.*;
import org.springframework.util.backoff.ExponentialBackOff;
@Configuration
public class KafkaErrorHandlingConfig {
    @Bean NewTopic orderCreatedTopic(){ return TopicBuilder.name("order-created").partitions(3).replicas(1).build(); }
    @Bean NewTopic orderCreatedDlt(){ return TopicBuilder.name("order-created.DLT").partitions(1).replicas(1).build(); }
    @Bean CommonErrorHandler errorHandler(KafkaTemplate<String,Object> template){
        ExponentialBackOff backOff = new ExponentialBackOff(1000L, 2.0);
        backOff.setMaxAttempts(3);
        return new DefaultErrorHandler(new DeadLetterPublishingRecoverer(template), backOff);
    }
}

package com.xyz.consumption.event;

import com.xyz.consumption.entity.Consumption;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class MeasurementEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(MeasurementEventPublisher.class);

    private final KafkaTemplate<String, ConsumptionMeasuredEvent> kafkaTemplate;
    private final String topic;

    public MeasurementEventPublisher(KafkaTemplate<String, ConsumptionMeasuredEvent> kafkaTemplate,
                                     @Value("${app.kafka.topic.measurements}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(Consumption c) {
        ConsumptionMeasuredEvent event = new ConsumptionMeasuredEvent(
                c.getMeasurementId(),
                "ConsommationMesuree",
                c.getMeasuredAt().toString(),
                c.getPedestalId(),
                c.getResource().name(),
                c.getQuantity(),
                c.getUnit());

        String key = String.valueOf(c.getPedestalId());

        kafkaTemplate.send(topic, key, event).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Echec de publication de l'evenement {}", event.eventId(), ex);
            } else {
                log.info("Evenement {} publie (partition {}, offset {})", event.eventId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}
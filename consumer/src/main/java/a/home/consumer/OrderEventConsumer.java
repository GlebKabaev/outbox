package a.home.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final ObjectMapper objectMapper;
    private final ProcessedEventService processedEventService;

    @KafkaListener(topics = "orders-topic", groupId = "inventory-service-group")
    @Transactional
    public void consume(String payload, @Header(KafkaHeaders.RECEIVED_KEY) String eventKey) {
        try {
            log.info("Получено сообщение для заказа: {}", eventKey);

            if (processedEventService.isAlreadyProcessed(eventKey)) {
                log.info("Событие {} уже обработано (дубликат). Игнорируем.", eventKey);
                return;
            }

            OrderEventDto orderData = objectMapper.readValue(payload, OrderEventDto.class);

            processInventory(orderData);

            processedEventService.markAsProcessed(eventKey);
            log.info("Заказ {} успешно обработан складом.", eventKey);

        } catch (Exception e) {
            log.error("Ошибка обработки заказа {}: {}", eventKey, e.getMessage());
            throw new RuntimeException("Сбой при обработке сообщения из Kafka", e);
        }
    }

    private void processInventory(OrderEventDto order) {
        log.info("Резервируем товары на сумму {} для клиента {}", order.getTotalAmount(), order.getCustomerId());
    }
}

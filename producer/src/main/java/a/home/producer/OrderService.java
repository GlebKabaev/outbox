package a.home.producer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OrderService(OrderRepository orderRepo, OutboxEventRepository outboxRepo, ObjectMapper mapper) {
        this.orderRepository = orderRepo;
        this.outboxEventRepository = outboxRepo;
        this.objectMapper = mapper;
    }

    @Transactional
    public void createOrder(OrderRequest request) throws Exception {
        Order order = new Order( request.getCustomerId(), request.getTotal());
        orderRepository.save(order);

        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setAggregateType("ORDER");
        outboxEvent.setAggregateId(order.getId().toString());
        outboxEvent.setEventType("ORDER_CREATED");
        outboxEvent.setPayload(objectMapper.writeValueAsString(order));

        outboxEventRepository.save(outboxEvent);
    }
}
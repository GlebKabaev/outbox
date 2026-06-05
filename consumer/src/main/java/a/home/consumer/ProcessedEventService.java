package a.home.consumer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProcessedEventService {

    private final ProcessedEventRepository repository;

    public boolean isAlreadyProcessed(String eventId) {
        return repository.existsById(eventId);
    }

    @Transactional
    public void markAsProcessed(String eventId) {
        repository.save(new ProcessedEvent(eventId));
    }
}
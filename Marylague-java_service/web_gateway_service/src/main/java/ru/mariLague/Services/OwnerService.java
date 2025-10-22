package ru.mariLague.Services;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.mariLague.Entities.DTO.Owner.DataOwner;
import ru.mariLague.Entities.DTO.Owner.DataOwnerResponse;
import ru.mariLague.Entities.DTO.Owner.DataUpdateOwner;
import ru.mariLague.Entities.DTO.Owner.OwnerSearchRequest;
import ru.mariLague.Entities.DTO.PageRequestDto;
import ru.mariLague.Entities.DTO.PageResultDto;

import java.util.concurrent.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class OwnerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    private final ConcurrentMap<String, CompletableFuture<DataOwnerResponse>> responseMap = new ConcurrentHashMap<>();

    @KafkaListener(topics = "owner.events", groupId = "owner-client")
    public void listenResponse(String message) {
        try {
            log.info("Received Kafka message: {}", message);
            DataOwnerResponse response = objectMapper.readValue(message, DataOwnerResponse.class);
            String operation = response.getOperation();

            if (operation == null) {
                log.error("Received response with null operation field: {}", message);
                return;
            }

            CompletableFuture<DataOwnerResponse> future = responseMap.get(operation);
            if (future != null) {
                future.complete(response);
                responseMap.remove(operation);
            } else {
                log.warn("No waiting request for operation {}", operation);
            }
        } catch (Exception e) {
            log.error("Error processing response: {}", e.getMessage(), e);
        }
    }


    public DataOwner create(DataOwner owner) {
        if (owner == null) {
            throw new IllegalArgumentException("Owner cannot be null");
        }

        try {
            String payload = objectMapper.writeValueAsString(owner);
            DataOwnerResponse response = sendAndWait("owner.create.command", payload, "CREATE_SUCCESS");
            if (response.getError() != null) throw new RuntimeException(response.getError());
            return objectMapper.readValue(response.getData(), DataOwner.class);
        } catch (Exception e) {
            throw new RuntimeException("Error in create owner", e);
        }
    }

    public DataOwner update(long id, DataOwner owner) {
        try {
            DataUpdateOwner updateOwner = new DataUpdateOwner(id, owner);
            String payload = objectMapper.writeValueAsString(updateOwner);
            DataOwnerResponse response = sendAndWait("owner.update.command", payload, "UPDATE_SUCCESS");
            if (response.getError() != null) throw new RuntimeException(response.getError());
            return objectMapper.readValue(response.getData(), DataOwner.class);
        } catch (Exception e) {
            throw new RuntimeException("Error in update owner", e);
        }
    }

    public void delete(long id) {
        try {
            String payload = objectMapper.writeValueAsString(id);
            DataOwnerResponse response = sendAndWait("owner.delete.command", payload, "DELETE_SUCCESS");
            if (response.getError() != null) throw new RuntimeException(response.getError());
        } catch (Exception e) {
            throw new RuntimeException("Error in delete owner", e);
        }
    }

    public void deleteAll() {
        try {
            String payload = "\"delete_all\"";
            DataOwnerResponse response = sendAndWait("owner.delete-all.command", payload, "DELETE_ALL_SUCCESS");
            if (response.getError() != null) throw new RuntimeException(response.getError());
        } catch (Exception e) {
            throw new RuntimeException("Error in delete all owners", e);
        }
    }

    public DataOwner get(long id) {
        try {
            String payload = objectMapper.writeValueAsString(id);
            DataOwnerResponse response = sendAndWait("owner.get.command", payload, "GET_SUCCESS");
            if (response.getError() != null) throw new RuntimeException(response.getError());
            return objectMapper.readValue(response.getData(), DataOwner.class);
        } catch (Exception e) {
            throw new RuntimeException("Error in get owner", e);
        }
    }

    public Page<DataOwner> getAll(PageRequestDto pageRequest) {
        return sendPagedRequest("owner.get-all.command", pageRequest, "GET_ALL_SUCCESS");
    }

    public Page<DataOwner> findByName(OwnerSearchRequest request) {
        return sendPagedRequest("owner.find-by-name.command", request, "FIND_BY_NAME_SUCCESS");
    }

    private Page<DataOwner> sendPagedRequest(String topic, Object requestObj, String expectedOp) {
        try {
            String payload = objectMapper.writeValueAsString(requestObj);
            DataOwnerResponse response = sendAndWait(topic, payload, expectedOp);
            if (response.getError() != null) throw new RuntimeException(response.getError());

            JavaType type = objectMapper.getTypeFactory()
                    .constructParametricType(PageResultDto.class, DataOwner.class);
            PageResultDto<DataOwner> dto = objectMapper.readValue(response.getData(), type);

            return new PageImpl<>(dto.getContent(), PageRequest.of(dto.getPageNumber(), dto.getPageSize()), dto.getTotalElements());
        } catch (Exception e) {
            throw new RuntimeException("Error in " + expectedOp, e);
        }
    }

    private DataOwnerResponse sendAndWait(String topic, String payload, String expectedOperation) {
        try {
            CompletableFuture<DataOwnerResponse> future = new CompletableFuture<>();
            if (expectedOperation == null) {
                throw new IllegalArgumentException("expectedOperation must not be null");
            }
            responseMap.put(expectedOperation, future);
            kafkaTemplate.send(topic, payload);
            return future.get(5, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            throw new RuntimeException("Timeout waiting for Kafka response for operation: " + expectedOperation);
        } catch (Exception e) {
            throw new RuntimeException("Error sending or receiving Kafka message", e);
        } finally {
            responseMap.remove(expectedOperation);
        }
    }
}

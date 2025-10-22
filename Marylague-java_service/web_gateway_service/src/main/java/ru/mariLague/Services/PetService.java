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
import ru.mariLague.Entities.DTO.PageResultDto;
import ru.mariLague.Entities.DTO.Pet.DataPet;
import ru.mariLague.Entities.DTO.Pet.DataPetResponse;
import ru.mariLague.Entities.DTO.PageRequestDto;
import ru.mariLague.Entities.DTO.Pet.DataUpdatePet;
import ru.mariLague.Entities.DTO.Pet.PetSearchRequest;

import java.util.concurrent.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class PetService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    private final ConcurrentMap<String, CompletableFuture<DataPetResponse>> responseMap = new ConcurrentHashMap<>();

    @KafkaListener(topics = "pet.events", groupId = "pet-client")
    public void listenResponse(String message) {
        try {
            log.info("Received Kafka message: {}", message);
            DataPetResponse response = objectMapper.readValue(message, DataPetResponse.class);
            String operation = response.getOperation();

            if (operation == null) {
                log.error("Received response with null operation field: {}", message);
                return;
            }

            CompletableFuture<DataPetResponse> future = responseMap.get(operation);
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

    public DataPet create(DataPet pet) {
        try {
            String payload = objectMapper.writeValueAsString(pet);
            DataPetResponse response = sendAndWait("pet.create.command", payload, "CREATE_SUCCESS");
            if (response.getError() != null) throw new RuntimeException(response.getError());
            return objectMapper.readValue(response.getData(), DataPet.class);
        } catch (Exception e) {
            throw new RuntimeException("Error in create pet", e);
        }
    }

    public DataPet update(long id, DataPet pet) {
        try {
            DataUpdatePet updatePet = new DataUpdatePet(id, pet);
            String payload = objectMapper.writeValueAsString(updatePet);
            DataPetResponse response = sendAndWait("pet.update.command", payload, "UPDATE_SUCCESS");
            if (response.getError() != null) throw new RuntimeException(response.getError());
            return objectMapper.readValue(response.getData(), DataPet.class);
        } catch (Exception e) {
            throw new RuntimeException("Error in update pet", e);
        }
    }

    public void delete(long id) {
        try {
            String payload = objectMapper.writeValueAsString(id);
            DataPetResponse response = sendAndWait("pet.delete.command", payload, "DELETE_SUCCESS");
            if (response.getError() != null) throw new RuntimeException(response.getError());
        } catch (Exception e) {
            throw new RuntimeException("Error in delete pet", e);
        }
    }

    public void deleteAll() {
        try {
            String payload = "\"delete_all\"";
            DataPetResponse response = sendAndWait("pet.delete-all.command", payload, "DELETE_ALL_SUCCESS");
            if (response.getError() != null) throw new RuntimeException(response.getError());
        } catch (Exception e) {
            throw new RuntimeException("Error in delete all pets", e);
        }
    }

    public DataPet get(long id) {
        try {
            String payload = objectMapper.writeValueAsString(id);
            DataPetResponse response = sendAndWait("pet.get.command", payload, "GET_SUCCESS");
            if (response.getError() != null) throw new RuntimeException(response.getError());
            return objectMapper.readValue(response.getData(), DataPet.class);
        } catch (Exception e) {
            throw new RuntimeException("Error in get pet", e);
        }
    }

    public Page<DataPet> getAll(PageRequestDto pageRequest) {
        return sendPagedRequest("pet.get-all.command", pageRequest, "GET_ALL_SUCCESS");
    }

    public Page<DataPet> findByBreed(PetSearchRequest request) {
        return sendPagedRequest("pet.find-by-breed.command", request, "FIND_BY_BREED_SUCCESS");
    }

    public Page<DataPet> findByColor(PetSearchRequest request) {
        return sendPagedRequest("pet.find-by-color.command", request, "FIND_BY_COLOR_SUCCESS");
    }

    public Page<DataPet> findByName(PetSearchRequest request) {
        return sendPagedRequest("pet.find-by-name.command", request, "FIND_BY_NAME_SUCCESS");
    }

    private Page<DataPet> sendPagedRequest(String topic, Object requestObj, String expectedOp) {
        try {
            String payload = objectMapper.writeValueAsString(requestObj);
            DataPetResponse response = sendAndWait(topic, payload, expectedOp);

            if (response.getError() != null) {
                throw new RuntimeException("Error from response: " + response.getError());
            }

            JavaType type = objectMapper.getTypeFactory()
                    .constructParametricType(PageResultDto.class, DataPet.class);
            PageResultDto<DataPet> dto = objectMapper.readValue(response.getData(), type);

            int pageNumber = Math.max(dto.getPageNumber(), 0);
            int pageSize = Math.max(dto.getPageSize(), 1);
            long totalElements = Math.max(dto.getTotalElements(), 0);

            return new PageImpl<>(dto.getContent(), PageRequest.of(pageNumber, pageSize), totalElements);

        } catch (Exception e) {
            throw new RuntimeException("Error in Kafka operation: " + expectedOp, e);
        }
    }

    private DataPetResponse sendAndWait(String topic, String payload, String expectedOperation) {
        try {
            CompletableFuture<DataPetResponse> future = new CompletableFuture<>();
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

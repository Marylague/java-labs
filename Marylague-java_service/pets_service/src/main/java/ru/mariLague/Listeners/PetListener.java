package ru.mariLague.Listeners;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mariLague.Entities.DTO.ResponseDTO.*;
import ru.mariLague.Service.PetService;
import ru.mariLague.Entities.DTO.DataPet;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PetListener {
    private final PetService service;
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @KafkaListener(topics = "pet.create.command")
    public void createPet(String message) {
        try {
            DataPet pet = objectMapper.readValue(message, DataPet.class);
            DataPet savedPet = service.save(pet);

            sendResponse("CREATE_SUCCESS", savedPet);
        } catch (Exception e) {
            sendError("CREATE_ERROR", e.getMessage());
            log.error("Error creating pet: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "pet.update.command")
    public void updatePet(String message) {
        try {
            DataUpdatePet requestPet = objectMapper.readValue(message, DataUpdatePet.class);
            DataPet updatedPet = service.update(requestPet.getPet(), requestPet.getId());

            sendResponse("UPDATE_SUCCESS", updatedPet);
        } catch (Exception e) {
            sendError("UPDATE_ERROR", e.getMessage());
            log.error("Error updating pet: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "pet.delete.command")
    public void deletePet(String message) {
        try {
            long id = objectMapper.readValue(message, Long.class);
            service.deleteById(id);

            sendResponse("DELETE_SUCCESS", id);
        } catch (Exception e) {
            sendError("DELETE_ERROR", e.getMessage());
            log.error("Error deleting pet: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "pet.delete-all.command")
    @Transactional
    public void deleteAll(@Payload String message) {
        try {
            service.deleteAll();
            sendResponse("DELETE_ALL_SUCCESS", "All pets deleted");
        } catch (Exception e) {
            sendError("DELETE_ALL_ERROR", e.getMessage());
            log.error("Error deleting all pets", e);
        }
    }

    @KafkaListener(topics = "pet.get.command")
    public void getPetById(@Payload String message) {
        try {
            long id = objectMapper.readValue(message, Long.class);
            DataPet pet = service.getById(id);

            sendResponse("GET_SUCCESS", pet);
        } catch (Exception e) {
            sendError("GET_ERROR", e.getMessage());
            log.error("Error getting pet: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "pet.get-all.command")
    public void getAll(@Payload String message) {
        try {
            PageRequestDto pageRequest = objectMapper.readValue(message, PageRequestDto.class);

            Pageable pageable = createPageable(pageRequest);

            Page<DataPet> pets = service.getAll(pageable);
            PageResultDto<DataPet> dto = new PageResultDto<>(
                    pets.getContent(),
                    pets.getNumber(),
                    pets.getSize(),
                    pets.getTotalElements()
            );
            sendResponse("GET_ALL_SUCCESS", dto);
        } catch (Exception e) {
            sendError("GET_ALL_ERROR", e.getMessage());
            log.error("Error getting all pets", e);
        }
    }

    @KafkaListener(topics = "pet.find-by-breed.command")
    public void findByBreed(@Payload String message) {
        try {
            PetSearchRequest request = objectMapper.readValue(message, PetSearchRequest.class);
            Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
            Page<DataPet> pets = service.findByBreed(request.getBreed(), pageable);
            sendResponse("FIND_BY_BREED_SUCCESS", pets);
        } catch (Exception e) {
            sendError("FIND_BY_BREED_ERROR", e.getMessage());
        }
    }

    @KafkaListener(topics = "pet.find-by-color.command")
    public void findByColor(@Payload String message) {
        try {
            PetSearchRequest request = objectMapper.readValue(message, PetSearchRequest.class);
            Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
            Page<DataPet> pets = service.findByColor(request.getColor(), pageable);
            sendResponse("FIND_BY_COLOR_SUCCESS", pets);
        } catch (Exception e) {
            sendError("FIND_BY_COLOR_ERROR", e.getMessage());
        }
    }

    @KafkaListener(topics = "pet.find-by-name.command")
    public void findByName(@Payload String message) {
        try {
            PetSearchRequest request = objectMapper.readValue(message, PetSearchRequest.class);
            Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
            Page<DataPet> pets = service.findByName(request.getName(), pageable);
            sendResponse("FIND_BY_NAME_SUCCESS", pets);
        } catch (Exception e) {
            sendError("FIND_BY_NAME_ERROR", e.getMessage());
        }
    }

    private void sendResponse(String operation, Object data) {
        try {
            if (operation == null) {
                log.error("Operation cannot be null in Kafka response");
                return;
            }

            DataPetResponse response = new DataPetResponse(
                    operation,
                    objectMapper.writeValueAsString(data),
                    null,
                    System.currentTimeMillis()
            );

            String responseJson = objectMapper.writeValueAsString(response);
            log.info("Sending Kafka response: {}", responseJson);
            kafkaTemplate.send("pet.events", responseJson);
        } catch (JsonProcessingException e) {
            log.error("Error sending response: {}", e.getMessage(), e);
        }
    }

    private void sendError(String operation, String error) {
        try {
            DataPetResponse response = new DataPetResponse(operation, null, error, System.currentTimeMillis());

            kafkaTemplate.send("pet.events", objectMapper.writeValueAsString(response));
        } catch (JsonProcessingException e) {
            log.error("Error sending error response: {}", e.getMessage());
        }
    }

    private Pageable createPageable(PageRequestDto dto) {
        if (dto.getSortBy() != null && dto.getSortDirection() != null) {
            return PageRequest.of(dto.getPage(), dto.getSize(), Sort.by(dto.getSortDirection(), dto.getSortBy()));
        } else {
            return PageRequest.of(dto.getPage(), dto.getSize());
        }
    }
}

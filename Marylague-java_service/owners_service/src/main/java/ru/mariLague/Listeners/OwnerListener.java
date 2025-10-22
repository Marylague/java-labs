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
import ru.mariLague.Entitys.DTO.DataOwner;
import ru.mariLague.Entitys.DTO.ResponseDTO.*;
import ru.mariLague.Service.OwnerService;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class OwnerListener {
    private final OwnerService service;
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @KafkaListener(topics = "owner.create.command")
    public void create(String message) {
        try {
            DataOwner owner = objectMapper.readValue(message, DataOwner.class);
            DataOwner savedOwner = service.save(owner);

            sendResponse("CREATE_SUCCESS", savedOwner);
        } catch (Exception e) {
            sendError("CREATE_ERROR", e.getMessage());
            log.error("Error creating owner: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "owner.update.command")
    public void update(String message) {
        try {
            DataUpdateOwner requestOwner = objectMapper.readValue(message, DataUpdateOwner.class);
            DataOwner updatedOwner = service.update(requestOwner.getOwner(), requestOwner.getId());

            sendResponse("UPDATE_SUCCESS", updatedOwner);
        } catch (Exception e) {
            sendError("UPDATE_ERROR", e.getMessage());
            log.error("Error updating owner: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "owner.delete.command")
    public void delete(String message) {
        try {
            long id = objectMapper.readValue(message, Long.class);
            service.deleteById(id);

            sendResponse("DELETE_SUCCESS", id);
        } catch (Exception e) {
            sendError("DELETE_ERROR", e.getMessage());
            log.error("Error deleting owner: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "owner.delete-all.command")
    @Transactional
    public void deleteAll(@Payload String message) {
        try {
            service.deleteAll();
            sendResponse("DELETE_ALL_SUCCESS", "All owners deleted");
        } catch (Exception e) {
            sendError("DELETE_ALL_ERROR", e.getMessage());
            log.error("Error deleting all owners", e);
        }
    }

    @KafkaListener(topics = "owner.get.command")
    public void get(@Payload String message) {
        try {
            long id = objectMapper.readValue(message, Long.class);
            DataOwner owner = service.getById(id);

            sendResponse("GET_SUCCESS", owner);
        } catch (Exception e) {
            sendError("GET_ERROR", e.getMessage());
            log.error("Error getting owner: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "owner.get-all.command")
    public void getAll(@Payload String message) {
        try {
            PageRequestDto pageRequest = objectMapper.readValue(message, PageRequestDto.class);

            Pageable pageable = createPageable(pageRequest);

            Page<DataOwner> pets = service.getAll(pageable);
            PageResultDto<DataOwner> dto = new PageResultDto<>(
                    pets.getContent(),
                    pets.getNumber(),
                    pets.getSize(),
                    pets.getTotalElements()
            );
            sendResponse("GET_ALL_SUCCESS", dto);
        } catch (Exception e) {
            sendError("GET_ALL_ERROR", e.getMessage());
            log.error("Error getting all owners", e);
        }
    }

    @KafkaListener(topics = "owner.find-by-name.command")
    public void findByName(@Payload String message) {
        try {
            OwnerSearchRequest request = objectMapper.readValue(message, OwnerSearchRequest.class);
            Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
            Page<DataOwner> owners = service.findByName(request.getName(), pageable);
            sendResponse("FIND_BY_NAME_SUCCESS", owners);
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

            DataOwnerResponse response = new DataOwnerResponse(
                    operation,
                    objectMapper.writeValueAsString(data),
                    null,
                    System.currentTimeMillis()
            );

            String responseJson = objectMapper.writeValueAsString(response);
            log.info("Sending Kafka response: {}", responseJson);
            kafkaTemplate.send("owner.events", responseJson);
        } catch (JsonProcessingException e) {
            log.error("Error sending response: {}", e.getMessage(), e);
        }
    }


    private void sendError(String operation, String error) {
        try {
            DataOwnerResponse response = new DataOwnerResponse(operation, null, error, System.currentTimeMillis());

            kafkaTemplate.send("owner.events", objectMapper.writeValueAsString(response));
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

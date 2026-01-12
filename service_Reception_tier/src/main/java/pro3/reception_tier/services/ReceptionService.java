package pro3.reception_tier.services;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro3.reception_tier.config.RabbitMQConfig;
import pro3.shared_dtos.dtos.Animal.AnimalInfoResponseDTO;
import pro3.shared_dtos.dtos.Animal.AnimalRegistrationRequestDTO;
import slaughterhouse.assignment.grpc.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReceptionService {

  private final RabbitTemplate rabbitTemplate;

  // "database-service" matches the name in application.properties
  @GrpcClient("database-service")
  private AnimalServiceGrpc.AnimalServiceBlockingStub animalStub;

  @Autowired
  public ReceptionService(RabbitTemplate rabbitTemplate) {
    this.rabbitTemplate = rabbitTemplate;
  }

  // ----------------------------------------------------
  // WRITES: Send to RabbitMQ
  // ----------------------------------------------------
  public String registerAnimal(AnimalRegistrationRequestDTO requestDTO) {
    try {
      // 1. Try the direct, synchronous gRPC call
      AnimalRegistrationRequest grpcRequest = dtoToGrpcRequest(requestDTO);
      animalStub.addAnimal(grpcRequest);

      System.out.println(" [✓] Saved immediately via gRPC.");
      return "CREATED"; // Signal that it was done immediately

    } catch (Exception e) {
      // 2. If gRPC fails (DB is down), fallback to RabbitMQ
      System.err.println(" [!] Database offline (" + e.getMessage() + "). Queuing request.");

      rabbitTemplate.convertAndSend(
          RabbitMQConfig.EXCHANGE_NAME,
          RabbitMQConfig.REGISTRATION_ROUTING_KEY,
          requestDTO
      );

      return "QUEUED"; // Signal that it was saved for later
    }
  }

  // ----------------------------------------------------
  // READS: Call gRPC directly
  // ----------------------------------------------------
  public AnimalInfoResponseDTO findAnimalByRegNo(String regNo) {
    try {
      GetAnimalByRegNoRequest request = GetAnimalByRegNoRequest.newBuilder()
          .setRegNo(regNo)
          .build();

      AnimalInfoResponse response = animalStub.getAnimalByRegNo(request);
      return grpcToDto(response);

    } catch (StatusRuntimeException e) {
      if (e.getStatus().getCode() == Status.NOT_FOUND.getCode()) {
        return null;
      }
      throw new RuntimeException("gRPC error: " + e.getMessage());
    }
  }

  public List<AnimalInfoResponseDTO> findAnimalsByDate(LocalDate date) {
    try {
      GetAnimalsByDateRequest request = GetAnimalsByDateRequest.newBuilder()
          .setDate(date.toString())
          .build();

      AnimalListResponse response = animalStub.getAnimalsByDate(request);
      return grpcListToDtoList(response);
    } catch (StatusRuntimeException e) {
      throw new RuntimeException("gRPC error: " + e.getMessage());
    }
  }

  public List<AnimalInfoResponseDTO> findAnimalsByOrigin(String origin) {
    try {
      GetAnimalsByOriginRequest request = GetAnimalsByOriginRequest.newBuilder()
          .setOrigin(origin)
          .build();

      AnimalListResponse response = animalStub.getAnimalsByOrigin(request);
      return grpcListToDtoList(response);
    } catch (StatusRuntimeException e) {
      throw new RuntimeException("gRPC error: " + e.getMessage());
    }
  }

  // ----------------------------------------------------
  // MAPPERS
  // ----------------------------------------------------
  private AnimalInfoResponseDTO grpcToDto(AnimalInfoResponse grpc) {
    return new AnimalInfoResponseDTO(
        grpc.getAnimalId(),
        grpc.getWeight(),
        grpc.getRegNo(),
        LocalDate.parse(grpc.getRegistrationDate()),
        grpc.getOrigin(),
        grpc.getIsButchered()
    );
  }

  private List<AnimalInfoResponseDTO> grpcListToDtoList(AnimalListResponse listResponse) {
    List<AnimalInfoResponseDTO> dtos = new ArrayList<>();
    for (AnimalInfoResponse grpc : listResponse.getAnimalsList()) {
      dtos.add(grpcToDto(grpc));
    }
    return dtos;
  }

  private AnimalRegistrationRequest dtoToGrpcRequest(AnimalRegistrationRequestDTO dto) {
    return AnimalRegistrationRequest.newBuilder()
        .setWeight(dto.getWeight())
        .setRegNo(dto.getRegNo())     // Protobuf converts snake_case (reg_no) to camelCase (setRegNo)
        .setOrigin(dto.getOrigin())
        .setDate(dto.getDate().toString()) // Converts LocalDate (YYYY-MM-DD) to String
        .build();
  }
}
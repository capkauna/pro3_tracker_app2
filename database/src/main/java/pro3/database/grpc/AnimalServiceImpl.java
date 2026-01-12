package pro3.database.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;
import pro3.database.services.AnimalService;
import pro3.database.services.IAnimalService;
import pro3.shared_dtos.dtos.Animal.AnimalInfoResponseDTO;
import pro3.shared_dtos.dtos.Animal.AnimalRegistrationRequestDTO;
import slaughterhouse.assignment.grpc.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

@GrpcService // This annotation makes this class a gRPC server that listens on the port defined in application.properties
public class AnimalServiceImpl extends AnimalServiceGrpc.AnimalServiceImplBase {

  private final IAnimalService animalService;

  @Autowired
  public AnimalServiceImpl(IAnimalService animalService) {
    this.animalService = animalService;
  }

  // ----------------------------------------------------
  // AddAnimal
  // ----------------------------------------------------
  @Override
  public void addAnimal(AnimalRegistrationRequest protoRequest,
      StreamObserver<AnimalInfoResponse> responseObserver) {
    try {
      // Convert from Protobuf Message -> DTO
      AnimalRegistrationRequestDTO requestDTO = protoToDto(protoRequest);

      // We just save data and return the result.
      AnimalInfoResponseDTO responseDTO = animalService.createAnimal(requestDTO);

      // Convert from DTO -> Protobuf Message
      AnimalInfoResponse protoResponse = dtoToProto(responseDTO);

      // Send the gRPC response back to the Logic Tier
      responseObserver.onNext(protoResponse);
      responseObserver.onCompleted();

    } catch (DateTimeParseException e) {
      responseObserver.onError(
          Status.INVALID_ARGUMENT
              .withDescription("Invalid date format. Please use YYYY-MM-DD.")
              .asRuntimeException()
      );
    } catch (Exception e) {
      responseObserver.onError(
          Status.INTERNAL
              .withDescription("Error saving animal: " + e.getMessage())
              .asRuntimeException()
      );
    }
  }

  // ----------------------------------------------------
  // GetAnimalByRegNo
  // ----------------------------------------------------
  @Override
  public void getAnimalByRegNo(GetAnimalByRegNoRequest request,
      StreamObserver<AnimalInfoResponse> responseObserver) {
    try {
      String regNo = request.getRegNo();
      Optional<AnimalInfoResponseDTO> optional = animalService.getAnimalByRegNo(regNo);

      if (optional.isEmpty()) {
        responseObserver.onError(
            Status.NOT_FOUND
                .withDescription("Animal with regNo " + regNo + " not found")
                .asRuntimeException()
        );
        return;
      }

      AnimalInfoResponse proto = dtoToProto(optional.get());
      responseObserver.onNext(proto);
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          Status.INTERNAL
              .withDescription("Failed to get animal: " + e.getMessage())
              .asRuntimeException()
      );
    }
  }

  // ----------------------------------------------------
  // GetAnimalsByOrigin
  // ----------------------------------------------------
  @Override
  public void getAnimalsByOrigin(GetAnimalsByOriginRequest request,
      StreamObserver<AnimalListResponse> responseObserver) {
    try {
      List<AnimalInfoResponseDTO> dtos = animalService.getAnimalsByOrigin(request.getOrigin());

      // Build the list response
      AnimalListResponse.Builder listBuilder = AnimalListResponse.newBuilder();
      for (AnimalInfoResponseDTO dto : dtos) {
        listBuilder.addAnimals(dtoToProto(dto));
      }

      responseObserver.onNext(listBuilder.build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          Status.INTERNAL
              .withDescription("Failed to get animals by origin: " + e.getMessage())
              .asRuntimeException()
      );
    }
  }

  // ----------------------------------------------------
  // GetAnimalsByDate
  // ----------------------------------------------------
  @Override
  public void getAnimalsByDate(GetAnimalsByDateRequest request,
      StreamObserver<AnimalListResponse> responseObserver) {
    try {
      LocalDate date = LocalDate.parse(request.getDate());
      List<AnimalInfoResponseDTO> dtos = animalService.getAnimalsByDate(date);

      AnimalListResponse.Builder listBuilder = AnimalListResponse.newBuilder();
      for (AnimalInfoResponseDTO dto : dtos) {
        listBuilder.addAnimals(dtoToProto(dto));
      }

      responseObserver.onNext(listBuilder.build());
      responseObserver.onCompleted();
    } catch (DateTimeParseException e) {
      responseObserver.onError(
          Status.INVALID_ARGUMENT
              .withDescription("Invalid date format. Please use YYYY-MM-DD.")
              .asRuntimeException()
      );
    } catch (Exception e) {
      responseObserver.onError(
          Status.INTERNAL
              .withDescription("Failed to get animals by date: " + e.getMessage())
              .asRuntimeException()
      );
    }
  }

  // ----------------------------------------------------
  // MarkAnimalAsButchered
  // ----------------------------------------------------
  @Override
  public void markAnimalAsButchered(MarkAnimalButchered request,
      StreamObserver<AnimalInfoResponse> responseObserver) {
    try {
      Optional<AnimalInfoResponseDTO> optional = animalService.markAnimalAsButchered(request.getAnimalId());

      if (optional.isEmpty()) {
        responseObserver.onError(
            Status.NOT_FOUND
                .withDescription("Animal with id " + request.getAnimalId() + " not found")
                .asRuntimeException()
        );
        return;
      }

      AnimalInfoResponse proto = dtoToProto(optional.get());
      responseObserver.onNext(proto);
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          Status.INTERNAL
              .withDescription("Failed to mark animal as butchered: " + e.getMessage())
              .asRuntimeException()
      );
    }
  }

  // ----------------------------------------------------
  // Helper Methods
  // ----------------------------------------------------
  private AnimalRegistrationRequestDTO protoToDto(AnimalRegistrationRequest proto) {
    AnimalRegistrationRequestDTO dto = new AnimalRegistrationRequestDTO();
    dto.setWeight(proto.getWeight());
    dto.setRegNo(proto.getRegNo());
    dto.setOrigin(proto.getOrigin());
    // Basic parse; error handling happens in the main method
    dto.setDate(LocalDate.parse(proto.getDate()));
    return dto;
  }

  private AnimalInfoResponse dtoToProto(AnimalInfoResponseDTO dto) {
    return AnimalInfoResponse.newBuilder()
        .setAnimalId(dto.getAnimalId())
        .setWeight(dto.getWeight())
        .setRegNo(dto.getRegNo())
        .setOrigin(dto.getOrigin())
        .setRegistrationDate(dto.getRegistrationDate().toString())
        .setIsButchered(dto.isButchered())
        .build();
  }
}
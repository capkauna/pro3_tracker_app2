package pro3.butchering.services;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import pro3.shared_dtos.dtos.Animal.AnimalInfoResponseDTO;
import pro3.shared_dtos.dtos.Part.PartCreationRequestDTO;
import slaughterhouse.assignment.grpc.*;

@Service
public class ButcheringService {

  @GrpcClient("database-service")
  private PartServiceGrpc.PartServiceBlockingStub partStub;

  /**
   * Triggered by RabbitMQ when an animal arrives from Reception.
   * NOW: It only updates the simulated "screen" for the worker.
   */
  public void processAnimal(AnimalInfoResponseDTO animal) {
    // In a real app, this might save to a "To Do" list in a simulation DB.
    // For now, we just log it so the console shows the flow.
    System.out.println(" [!] Animal Arrived at Station: " + animal.getRegNo() + " (ID: " + animal.getAnimalId() + ")");
    System.out.println("     Waiting for worker to register parts via REST...");
  }

  /**
   * CALLED MANUALLY via REST Controller.
   * This is the worker scanning a part and putting it in a tray.
   */
  public String registerPart(PartCreationRequestDTO part) {
    try {
      // 1. Find a suitable tray via gRPC
      FindTrayRequest findRequest = FindTrayRequest.newBuilder()
          .setPartType(part.getType().name())
          .setWeightRequired(part.getWeight())
          .build();

      TrayResponse trayResponse = partStub.findAvailableTray(findRequest);
      int trayId = trayResponse.getTrayId();

      // 2. If no tray found, create a new one
      if (trayId == -1) {
        System.out.println("   [+] Creating new tray for type " + part.getType());
        CreateTrayRequest createRequest = CreateTrayRequest.newBuilder()
            .setPartType(part.getType().name())
            .setMaxCapacity(100.0) // Configurable max capacity
            .build();
        trayId = partStub.createNewTray(createRequest).getTrayId();
      }

      // 3. Save the part and link it to the tray
      RegisterPartRequest registerRequest = RegisterPartRequest.newBuilder()
          .setAnimalId(part.getAnimalId())
          .setPartType(part.getType().name())
          .setWeight(part.getWeight())
          .setTrayId(trayId)
          .build();

      PartResponse savedPart = partStub.registerPart(registerRequest);

      String message = String.format("Saved Part %s (ID: %d) into Tray %d",
          part.getType(), savedPart.getPartId(), savedPart.getTrayId());
      System.out.println("   [->] " + message);
      return message;

    } catch (Exception e) {
      System.err.println("   [!] Error registering part: " + e.getMessage());
      throw new RuntimeException("Failed to register part: " + e.getMessage());
    }
  }
}
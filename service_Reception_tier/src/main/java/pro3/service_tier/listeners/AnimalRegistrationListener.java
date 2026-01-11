package pro3.service_tier.listeners;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import pro3.service_tier.config.RabbitMQConfig; // Ensure you have this class from previous steps
import pro3.shared_dtos.dtos.Animal.AnimalRegistrationRequestDTO;
import slaughterhouse.assignment.grpc.AnimalRegistrationRequest;
import slaughterhouse.assignment.grpc.AnimalServiceGrpc;

@Component
public class AnimalRegistrationListener {

  private static final Logger log = LoggerFactory.getLogger(AnimalRegistrationListener.class);

  // Inject the gRPC client to talk to the Database Tier
  @GrpcClient("database-service")
  private AnimalServiceGrpc.AnimalServiceBlockingStub animalStub;

  // Listen to the specific queue defined in your Config
  @RabbitListener(queues = "q.animal-registration")
  public void handleAnimalRegistration(AnimalRegistrationRequestDTO requestDTO) {
    log.info(" [RABBIT LISTENER] Received registration request for RegNo: {}", requestDTO.getRegNo());

    try {
      // 1. Convert DTO -> Proto (Prepare for gRPC call)
      AnimalRegistrationRequest grpcRequest = AnimalRegistrationRequest.newBuilder()
          .setWeight(requestDTO.getWeight())
          .setRegNo(requestDTO.getRegNo())
          .setOrigin(requestDTO.getOrigin())
          .setDate(requestDTO.getDate().toString())
          .build();

      // 2. Call the Database Tier synchronously
      animalStub.addAnimal(grpcRequest);
      log.info(" [RABBIT LISTENER] Recovered and saved animal from queue.");



    } catch (Exception e) {
      log.error(" [RABBIT LISTENER] DB still down. Throwing exception to retry later.");

      // CRITICAL: Throwing an exception here tells RabbitMQ "I failed, please put this message back in the queue!"
      throw new RuntimeException("DB Connection failed, requeue message");
    }
  }
}
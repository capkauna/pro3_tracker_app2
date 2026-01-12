package pro3.reception_tier.listeners;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import pro3.shared_dtos.dtos.Animal.AnimalInfoResponseDTO;
import pro3.shared_dtos.dtos.Animal.AnimalRegistrationRequestDTO;
import slaughterhouse.assignment.grpc.AnimalInfoResponse;
import slaughterhouse.assignment.grpc.AnimalRegistrationRequest;
import slaughterhouse.assignment.grpc.AnimalServiceGrpc;

import java.time.LocalDate;

@Component
public class AnimalRegistrationListener {

  private static final Logger log = LoggerFactory.getLogger(AnimalRegistrationListener.class);

  // Inject the gRPC client to talk to the Database Tier
  @GrpcClient("database-service")
  private AnimalServiceGrpc.AnimalServiceBlockingStub animalStub;
  //inject rabbitmq template for publishing events
  @Autowired
  private RabbitTemplate rabbitTemplate;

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


      AnimalInfoResponse response = animalStub.addAnimal(grpcRequest); // Capture the response!

      log.info(" [✓] Animal saved to DB. ID: {}", response.getAnimalId());

      // 3. NEW: Publish "Animal Ready" event for Butchering
      // We map the gRPC response back to a DTO to send it to the queue
      AnimalInfoResponseDTO savedAnimal = new AnimalInfoResponseDTO(
          response.getAnimalId(),
          response.getWeight(),
          response.getRegNo(),
          LocalDate.parse(response.getRegistrationDate()),
          response.getOrigin(),
          false
      );

      rabbitTemplate.convertAndSend(
          "slaughterhouse.exchange",
          "animal.butchering.ready", // New Routing Key
          savedAnimal
      );

      log.info(" [=>] Published 'animal.butchering.ready' event.");



    } catch (Exception e) {
      log.error(" [RABBIT LISTENER] DB still down. Throwing exception to retry later.");

      // CRITICAL: Throwing an exception here tells RabbitMQ "I failed, please put this message back in the queue!"
      throw new RuntimeException("DB Connection failed, requeue message");
    }
  }
}
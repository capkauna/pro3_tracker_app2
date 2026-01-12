package pro3.butchering.listeners;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import pro3.butchering.services.ButcheringService;
import pro3.shared_dtos.dtos.Animal.AnimalInfoResponseDTO;

@Component
public class ButcheringListener {

  private final ButcheringService butcheringService;

  public ButcheringListener(ButcheringService butcheringService) {
    this.butcheringService = butcheringService;
  }

  @RabbitListener(queues = "q.animal-butchering")
  public void onAnimalReady(AnimalInfoResponseDTO animalDTO) {
    // The animal is registered and safe in the DB. Now we cut it.
    butcheringService.processAnimal(animalDTO);
  }
}
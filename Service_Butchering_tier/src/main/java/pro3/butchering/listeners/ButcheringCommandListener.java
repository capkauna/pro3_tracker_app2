package pro3.butchering.listeners;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import pro3.butchering.services.ButcheringService;
import pro3.butchering.services.PackagingService;
import pro3.shared_dtos.dtos.Part.PartCreationRequestDTO;
import java.util.List;
import java.util.Map;

@Component
public class ButcheringCommandListener {

  private final ButcheringService butcheringService;
  private final PackagingService packagingService;

  public ButcheringCommandListener(ButcheringService butcheringService, PackagingService packagingService) {
    this.butcheringService = butcheringService;
    this.packagingService = packagingService;
  }

  // Handle "Register Part"
  @RabbitListener(queues = "q.butchering-commands")
  // Note: Since we have mixed types (Part vs Pack), we might need two methods
  // OR separate queues. For simplicity, let's assume separate queues
  // or use a "container" object.
  // SIMPLEST FIX: Use the Routing Key in the listener annotation!
  public void handleCommands() {}

  @RabbitListener(bindings = @org.springframework.amqp.rabbit.annotation.QueueBinding(
      value = @org.springframework.amqp.rabbit.annotation.Queue(value = "q.butchering.parts"),
      exchange = @org.springframework.amqp.rabbit.annotation.Exchange(value = "slaughterhouse.exchange", type = "topic"),
      key = "butchering.part.register"
  ))
  public void onRegisterPart(PartCreationRequestDTO dto) {
    System.out.println(" [CMD] Received Part Registration Command via Queue");
    butcheringService.registerPart(dto);
  }

  @RabbitListener(bindings = @org.springframework.amqp.rabbit.annotation.QueueBinding(
      value = @org.springframework.amqp.rabbit.annotation.Queue(value = "q.butchering.packing"),
      exchange = @org.springframework.amqp.rabbit.annotation.Exchange(value = "slaughterhouse.exchange", type = "topic"),
      key = "butchering.product.pack"
  ))
  public void onPackProduct(Map<String, Object> payload) {
    System.out.println(" [CMD] Received Packing Command via Queue");
    packagingService.createProduct(
        (String) payload.get("category"),
        (String) payload.get("partType"),
        (List<Integer>) payload.get("partIds")
    );
  }
}
package pro3.client;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import pro3.client.client.SystemRestClient;
import pro3.client.config.ClientRabbitConfig;
import pro3.shared_dtos.dtos.Animal.AnimalRegistrationRequestDTO;
import pro3.shared_dtos.dtos.Part.PartCreationRequestDTO;
import pro3.shared_dtos.dtos.extra.PartType;

import java.time.LocalDate;
import java.util.*;

@Component
public class ConsoleClient implements CommandLineRunner {

  private final RabbitTemplate rabbitTemplate;
  private final SystemRestClient restClient; // The helper we made to find ports 8080/8081
  private final Scanner scanner = new Scanner(System.in);

  public ConsoleClient(RabbitTemplate rabbitTemplate, SystemRestClient restClient) {
    this.rabbitTemplate = rabbitTemplate;
    this.restClient = restClient;
  }

  @Override
  public void run(String... args) {
    // This loop keeps the application alive and interactive
    System.out.println("=========================================");
    System.out.println("   SLAUGHTERHOUSE CLIENT (HYBRID MODE)   ");
    System.out.println("=========================================");

    while (true) {
      System.out.println("\nSelect Action:");
      System.out.println("1. Register Animal (sends to RabbitMQ)");
      System.out.println("2. Register Part   (sends to RabbitMQ)");
      System.out.println("3. Pack Product    (sends to RabbitMQ)");
      System.out.println("4. View All Animals (fetches via HTTP)");
      System.out.println("5. Trace Product    (fetches via HTTP)");
      System.out.println("6. Exit");
      System.out.print("> ");

      String choice = scanner.nextLine();

      try {
        switch (choice) {
          case "1" -> registerAnimal();
          case "2" -> registerPart();
          case "3" -> packProduct();
          case "4" -> viewAnimals();
          case "5" -> traceProduct();
          case "6" -> System.exit(0);
          default -> System.out.println("Invalid option.");
        }
      } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
      }
    }
  }

  // --- WRITE OPERATIONS (To RabbitMQ) ---

  private void registerAnimal() {
    System.out.print("RegNo: ");
    String regNo = scanner.nextLine();
    System.out.print("Weight: ");
    double weight = Double.parseDouble(scanner.nextLine());
    System.out.print("Origin: ");
    String origin = scanner.nextLine();

    AnimalRegistrationRequestDTO dto = new AnimalRegistrationRequestDTO(
        LocalDate.now(), weight, regNo, origin
    );

    rabbitTemplate.convertAndSend(
        ClientRabbitConfig.EXCHANGE_NAME,
        ClientRabbitConfig.KEY_REGISTER_ANIMAL,
        dto
    );
    System.out.println(">> Command sent to Queue!");
  }

  private void registerPart() {
    System.out.print("Type (Type1, Type2...): ");
    String type = scanner.nextLine();
    System.out.print("Animal ID: ");
    int aid = Integer.parseInt(scanner.nextLine());
    System.out.print("Weight: ");
    double w = Double.parseDouble(scanner.nextLine());

    PartCreationRequestDTO dto = new PartCreationRequestDTO(PartType.valueOf(type), aid, w);

    rabbitTemplate.convertAndSend(
        ClientRabbitConfig.EXCHANGE_NAME,
        ClientRabbitConfig.KEY_REGISTER_PART,
        dto
    );
    System.out.println(">> Command sent to Queue!");
  }

  private void packProduct() {
    System.out.print("Category (SAME_TYPE / HALF_ANIMAL): ");
    String cat = scanner.nextLine();

    Map<String, Object> map = new HashMap<>();
    map.put("category", cat);

    if("SAME_TYPE".equals(cat)) {
      System.out.print("Part Type: ");
      map.put("partType", scanner.nextLine());
    }

    System.out.print("Part IDs (e.g. 1,2,3): ");
    String[] ids = scanner.nextLine().split(",");
    List<Integer> list = new ArrayList<>();
    for(String s : ids) list.add(Integer.parseInt(s.trim()));
    map.put("partIds", list);

    rabbitTemplate.convertAndSend(
        ClientRabbitConfig.EXCHANGE_NAME,
        ClientRabbitConfig.KEY_PACK_PRODUCT,
        map
    );
    System.out.println(">> Command sent to Queue!");
  }

  // --- READ OPERATIONS (Direct HTTP) ---

  private void viewAnimals() {
    var list = restClient.getAllAnimals();
    System.out.println("--- ANIMALS ---");
    list.forEach(a -> System.out.println("#" + a.getAnimalId() + " " + a.getRegNo()));
  }

  private void traceProduct() {
    System.out.print("Product ID to trace: ");
    int id = Integer.parseInt(scanner.nextLine());
    var results = restClient.traceProduct(id);
    System.out.println("--- ORIGIN ANIMALS ---");
    results.forEach(System.out::println);
  }
}
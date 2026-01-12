package pro3.client.client;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import pro3.shared_dtos.dtos.Animal.AnimalInfoResponseDTO;
import java.time.LocalDate;
import java.util.List;

@Component
public class SystemRestClient {

  private final RestClient restClient;

  // Define the base URLs for your services
  // 8080 is Reception (HTTP or HTTPS depending on your config)
  private static final String RECEPTION_URL = "https://localhost:8443/api";
  // 8081 is Butchering/Factory
  private static final String FACTORY_URL = "http://localhost:8081/api";

  public SystemRestClient(RestClient.Builder builder) {
    // We inject the builder so we can build clients with specific URLs on the fly
    this.restClient = builder.build();
  }

  // ================= RECEPTION TIER (Port 8443) =================

  public AnimalInfoResponseDTO getAnimalById(int id) {
    return restClient.get()
        .uri(RECEPTION_URL + "/animals/{id}", id) // Explicitly use 8443
        .retrieve()
        .body(AnimalInfoResponseDTO.class);
  }

  public List<AnimalInfoResponseDTO> getAllAnimals() {
    return restClient.get()
        .uri(RECEPTION_URL + "/animals")
        .retrieve()
        .body(new ParameterizedTypeReference<List<AnimalInfoResponseDTO>>() {});
  }

  public List<AnimalInfoResponseDTO> getAnimalsByDate(LocalDate date) {
    return restClient.get()
        .uri(RECEPTION_URL + "/animals?date=" + date.toString())
        .retrieve()
        .body(new ParameterizedTypeReference<List<AnimalInfoResponseDTO>>() {});
  }

  public List<AnimalInfoResponseDTO> getAnimalsByOrigin(String origin) {
    return restClient.get()
        .uri(RECEPTION_URL + "/animals?origin=" + origin)
        .retrieve()
        .body(new ParameterizedTypeReference<List<AnimalInfoResponseDTO>>() {});
  }

  // ================= BUTCHERING TIER (Port 8081) =================

  public List<String> traceProduct(int productId) {
    try {
      return restClient.get()
          .uri(FACTORY_URL + "/factory/trace/product/{id}", productId) // Explicitly use 8081
          .retrieve()
          .body(new ParameterizedTypeReference<List<String>>() {});
    } catch (Exception e) {
      return List.of("Could not reach Factory Service or ID not found.");
    }
  }

  public List<String> traceAnimalHistory(String regNo) {
    try {
      return restClient.get()
          .uri(FACTORY_URL + "/factory/trace/animal/{regNo}", regNo) // Explicitly use 8081
          .retrieve()
          .body(new ParameterizedTypeReference<List<String>>() {});
    } catch (Exception e) {
      return List.of("Could not reach Factory Service or Animal not found.");
    }
  }
}
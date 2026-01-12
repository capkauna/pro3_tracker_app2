package pro3.butchering.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pro3.butchering.services.PackagingService;
import pro3.butchering.services.TraceabilityService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/factory")
public class FactoryController {

  private final PackagingService packagingService;
  private final TraceabilityService traceabilityService;

  public FactoryController(PackagingService packagingService, TraceabilityService traceabilityService) {
    this.packagingService = packagingService;
    this.traceabilityService = traceabilityService;
  }

  // --- PACKAGING ENDPOINTS ---

  // Manual action: "Pack these parts into a product"
  // POST body: { "category": "SAME_TYPE", "partType": "Type1", "partIds": [1, 2, 3] }
  @PostMapping("/pack")
  public ResponseEntity<String> packProduct(@RequestBody Map<String, Object> payload) {
    String category = (String) payload.get("category");
    String partType = (String) payload.get("partType");
    List<Integer> partIds = (List<Integer>) payload.get("partIds");

    String result = packagingService.createProduct(category, partType, partIds);
    return ResponseEntity.ok(result);
  }

  // --- TRACEABILITY ENDPOINTS ---

  // Query: "Which animals are in this product?"
  @GetMapping("/trace/product/{id}")
  public ResponseEntity<List<String>> traceProduct(@PathVariable int id) {
    return ResponseEntity.ok(traceabilityService.getAnimalsInProduct(id));
  }

  // Query: "Where did this cow go?"
  @GetMapping("/trace/animal/{regNo}")
  public ResponseEntity<List<String>> traceAnimal(@PathVariable String regNo) {
    return ResponseEntity.ok(traceabilityService.getProductsFromAnimal(regNo));
  }
}
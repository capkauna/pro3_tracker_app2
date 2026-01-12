package pro3.butchering.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pro3.butchering.services.ButcheringService;
import pro3.shared_dtos.dtos.Part.PartCreationRequestDTO;

@RestController
@RequestMapping("/api/butchering")
public class ButcheringController {

  private final ButcheringService butcheringService;

  public ButcheringController(ButcheringService butcheringService) {
    this.butcheringService = butcheringService;
  }

  // Manual Endpoint: "I just cut a part, register it!"
  @PostMapping("/register-part")
  public ResponseEntity<String> registerPartManually(@RequestBody PartCreationRequestDTO request) {

    String result = butcheringService.registerPart(request);
    return ResponseEntity.ok(result);
  }
}
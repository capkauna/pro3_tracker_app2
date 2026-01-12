package pro3.reception_tier.controllers;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pro3.reception_tier.services.ReceptionService;
import pro3.shared_dtos.dtos.Animal.AnimalInfoResponseDTO;
import pro3.shared_dtos.dtos.Animal.AnimalRegistrationRequestDTO;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/animals")
public class AnimalRegistrationController {

  private final ReceptionService receptionService;

  public AnimalRegistrationController(ReceptionService receptionService) {
    this.receptionService = receptionService;
  }

  @PostMapping
  public ResponseEntity<?> registerAnimal(@Valid @RequestBody AnimalRegistrationRequestDTO request) {

    // Call service and get the status result
    String result = receptionService.registerAnimal(request);

    if ("CREATED".equals(result)) {
      return ResponseEntity.status(HttpStatus.CREATED).build();
    } else {
      // "QUEUED"
      return ResponseEntity.accepted().build();
    }
  }

  @GetMapping("/{regNo}")
  public ResponseEntity<AnimalInfoResponseDTO> getAnimalByRegNo(@PathVariable String regNo) {
    AnimalInfoResponseDTO animal = receptionService.findAnimalByRegNo(regNo);
    return (animal != null) ? ResponseEntity.ok(animal) : ResponseEntity.notFound().build();
  }

  @GetMapping("/by-date")
  public ResponseEntity<List<AnimalInfoResponseDTO>> getAnimalsByDate(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
    return ResponseEntity.ok(receptionService.findAnimalsByDate(date));
  }

  @GetMapping("/by-origin")
  public ResponseEntity<List<AnimalInfoResponseDTO>> getAnimalsByOrigin(@RequestParam String origin) {
    return ResponseEntity.ok(receptionService.findAnimalsByOrigin(origin));
  }
}
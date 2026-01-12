package pro3.database.services;

import org.springframework.transaction.annotation.Transactional;
import pro3.shared_dtos.dtos.Animal.AnimalInfoResponseDTO;
import pro3.shared_dtos.dtos.Animal.AnimalRegistrationRequestDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IAnimalService
{
  AnimalInfoResponseDTO createAnimal(AnimalRegistrationRequestDTO requestDTO);
  Optional<AnimalInfoResponseDTO> getAnimalByRegNo(String regNo);
  List<AnimalInfoResponseDTO> getAnimalsByOrigin(String origin);
  List<AnimalInfoResponseDTO> getAnimalsByDate(LocalDate date);
  Optional<AnimalInfoResponseDTO> markAnimalAsButchered(int animalId);
  List<AnimalInfoResponseDTO> getAllAnimals();
  AnimalInfoResponseDTO getAnimalById(int animalId);
  AnimalInfoResponseDTO updateAnimal(AnimalInfoResponseDTO animalDTO);
  void deleteAnimal(int animalId);
}

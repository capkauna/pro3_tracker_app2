package pro3.database.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pro3.database.entities.Animal;
import pro3.database.mappers.DTOMapper;
import pro3.database.repository.AnimalRepository;
import pro3.shared_dtos.dtos.Animal.AnimalInfoResponseDTO;
import pro3.shared_dtos.dtos.Animal.AnimalRegistrationRequestDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Animal-related business logic.
 * This class acts as the "bridge" between the gRPC/API layer
 * and the database (Repository) layer.
 */
@Service
public class AnimalService implements IAnimalService{

    private final AnimalRepository animalRepository;

    @Autowired
    public AnimalService(AnimalRepository animalRepository) {
        this.animalRepository = animalRepository;
    }

    /**
     * Registers a new animal in the system.
     * @Transactional is meant for database writing operation safety - ensures atomicity (all-or-nothing)
     */

    @Transactional
    public AnimalInfoResponseDTO createAnimal(AnimalRegistrationRequestDTO requestDTO) {
        // Map DTO -> entity
        Animal newAnimal = DTOMapper.animalRegToEntity(requestDTO);

        // Persist
        Animal saved = animalRepository.save(newAnimal);

        // Map entity -> DTO
        return DTOMapper.animalToDTO(saved);
    }

  /**
   * Find a single animal by its registration number.
   * readonly transactional is future-proofing in case the query returns involve multiple entities
   */

  @Transactional(readOnly = true) public Optional<AnimalInfoResponseDTO> getAnimalByRegNo(
      String regNo)
  {
    return animalRepository.findByRegNo(regNo).map(DTOMapper::animalToDTO);
  }

    /**
     * Find all animals from a specific origin.
     */
    @Transactional(readOnly = true)
    public List<AnimalInfoResponseDTO> getAnimalsByOrigin(String origin) {
        return DTOMapper.animalToDTOList(
                animalRepository.findByOrigin(origin)
        );
    }

    /**
     * Find all animals registered on a specific date.
     */
    @Transactional(readOnly = true)
    public List<AnimalInfoResponseDTO> getAnimalsByDate(LocalDate date) {
        return DTOMapper.animalToDTOList(
                animalRepository.findByRegistrationDate(date)
        );
    }

    /**
     * Mark an animal as butchered.
     */
    @Transactional
    public Optional<AnimalInfoResponseDTO> markAnimalAsButchered(int animalId) {
        return animalRepository.findById(animalId)
                .map(animal -> {
                    animal.setButchered(true);
                    Animal saved = animalRepository.save(animal);
                    return DTOMapper.animalToDTO(saved);
                });
    }

  //other CRUD methods
  @Transactional(readOnly = true)
  public List<AnimalInfoResponseDTO> getAllAnimals()
  {
    return DTOMapper.animalToDTOList(animalRepository.findAll());
  }

  @Transactional(readOnly = true)
  public AnimalInfoResponseDTO getAnimalById(int animalId)
  {
    return DTOMapper.animalToDTO(animalRepository.findById(animalId).get());
  }

  @Transactional public AnimalInfoResponseDTO updateAnimal(AnimalInfoResponseDTO animalDTO)
  {
    Animal animal = animalRepository.findById(animalDTO.getAnimalId()).orElseThrow(() -> new RuntimeException("Animal with id " + animalDTO.getAnimalId() + " not found"));
    // Update fields only if they are present
    if (animalDTO.getRegNo() != null && !animalDTO.getRegNo().isEmpty()) {
      animal.setRegNo(animalDTO.getRegNo());
    }
    if (animalDTO.getWeight() > 0) {
      animal.setWeight(animalDTO.getWeight());
    }
    if (animalDTO.getOrigin() != null) {
      animal.setOrigin(animalDTO.getOrigin());
    }
    if (animalDTO.getRegistrationDate() != null) {
      animal.setRegistrationDate(animalDTO.getRegistrationDate());
    }
    //leaving the butchered change to its specific method

    Animal updatedAnimal = animalRepository.save(animal);
    return DTOMapper.animalToDTO(updatedAnimal);
  }

  @Transactional public void deleteAnimal(int animalId)
  {
    if (!animalRepository.existsById(animalId)) {
      throw new RuntimeException("Animal with id " + animalId + " not found");
    }
    animalRepository.deleteById(animalId);
  }
}
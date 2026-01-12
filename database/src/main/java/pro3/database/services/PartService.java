package pro3.database.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pro3.database.entities.Animal;
import pro3.database.entities.Part;
import pro3.database.entities.Tray;
import pro3.database.repository.AnimalRepository;
import pro3.database.repository.PartRepository;
import pro3.database.repository.TrayRepository;
import pro3.shared_dtos.dtos.extra.PartType;

import java.util.List;
import java.util.Optional;

@Service public class PartService implements IPartService
{

  private final PartRepository partRepository;
  private final TrayRepository trayRepository;
  private final AnimalRepository animalRepository;

  public PartService(PartRepository partRepository, TrayRepository trayRepository, AnimalRepository animalRepository)
  {
    this.partRepository = partRepository;
    this.trayRepository = trayRepository;
    this.animalRepository = animalRepository;
  }

  /**
   * Looks for an existing tray that matches the type and has enough space.
   * Returns the first match, or empty if none found.
   */
  public Optional<Tray> findAvailableTray(PartType type, double weightRequired)
  {
    // Use the repository method you defined to find non-full trays
    List<Tray> candidates = trayRepository.findByTypeAndIsFullIsFalseAndIsPackagedIsFalse(
        type);

    return candidates.stream().filter(tray -> tray.hasCapacity(weightRequired))
        .findFirst();
  }

  @Transactional public Tray createNewTray(PartType type, double maxCapacity)
  {
    Tray newTray = new Tray(type, maxCapacity);
    return trayRepository.save(newTray);
  }

  @Transactional
  public Part registerPart(PartType type, int animalId, double weight, int trayId) {
    //  Get the Tray
    Tray tray = trayRepository.findById(trayId)
        .orElseThrow(() -> new RuntimeException("Tray not found: " + trayId));

    // Create the Part
    Part part = new Part(type, animalId, weight);
    part.setTrayId(tray.getId());

    //  Update Tray Logic
    tray.addPart(part);
    trayRepository.save(tray);

    // 4. Save the Part
    Part savedPart = partRepository.save(part);

    // --- Update the Animal! ---
    // We find the animal and mark it as butchered.
    Animal animal = animalRepository.findById(animalId)
        .orElseThrow(() -> new RuntimeException("Animal not found: " + animalId));

    if (!animal.isButchered()) {
      animal.setButchered(true);
      animalRepository.save(animal);
      System.out.println("Marked Animal " + animalId + " as butchered.");
    }

    return savedPart;
  }
}

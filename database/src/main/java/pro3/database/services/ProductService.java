package pro3.database.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pro3.database.entities.*;
import pro3.database.repository.PartRepository;
import pro3.database.repository.ProductRepository;
import pro3.database.repository.TrayRepository;
import pro3.shared_dtos.dtos.extra.PartType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProductService {

  private final ProductRepository productRepository;
  private final PartRepository partRepository;
  private final TrayRepository trayRepository;

  public ProductService(ProductRepository productRepository,
      PartRepository partRepository,
      TrayRepository trayRepository) {
    this.productRepository = productRepository;
    this.partRepository = partRepository;
    this.trayRepository = trayRepository;
  }

  @Transactional
  public Product registerProduct(String category, String partTypeStr, List<Integer> partIds) {
    Product product;

    // 1. Create the specific Product subclass
    if ("HALF_ANIMAL".equalsIgnoreCase(category)) {
      product = new HalfAnimalProduct();
      // HalfAnimal accepts mixed parts, logic handled in entity
    } else {
      // Assume SAME_TYPE
      // We parse the string to the Enum. If it's invalid, Java throws IllegalArgumentException
      PartType type = PartType.valueOf(partTypeStr);
      product = new SameTypeProduct(type);
    }

    // 2. Save Product first to generate the ID
    product = productRepository.save(product);

    // 3. Link Parts to this Product
    List<Part> parts = partRepository.findAllById(partIds);

    // We will track which trays these parts came from to check their status later
    Set<Integer> affectedTrayIds = new HashSet<>();

    for (Part part : parts) {
      // Safety Check: Can't pack a part that's already packed
      if (part.getProductId() != null) {
        throw new IllegalStateException("Part " + part.getId() + " is already packaged!");
      }

      // Link in DB
      part.setProductId(product.getId());
      part.setPackaged(true);

      // Collect the tray ID for the final check
      if (part.getTrayId() != null) {
        affectedTrayIds.add(part.getTrayId());
      }

      // Add to Entity list (optional, but good for consistency in the current transaction)
      if (product instanceof SameTypeProduct) {
        ((SameTypeProduct) product).addPart(part);
      } else if (product instanceof HalfAnimalProduct) {
        ((HalfAnimalProduct) product).addPart(part);
      }
    }

    // 4. Save updated parts
    partRepository.saveAll(parts);

    // 5. Check affected trays: Are they now fully processed?
    updateTrayStatuses(affectedTrayIds);

    return product;
  }

  /**
   * Checks if the trays are now empty (all parts packaged) and updates their status.
   */
  private void updateTrayStatuses(Set<Integer> trayIds) {
    for (Integer trayId : trayIds) {
      // Fetch the tray safely
      Tray tray = trayRepository.findById(trayId)
          .orElseThrow(() -> new RuntimeException("Tray not found: " + trayId));

      // If it's already marked packaged, skip it
      if (tray.isPackaged()) continue;

      // Find ALL parts that ever belonged to this tray
      List<Part> partsInTray = partRepository.findByTrayId(trayId);

      // Check: Are ALL parts in this tray packaged?
      boolean allPackaged = partsInTray.stream().allMatch(Part::isPackaged);

      if (allPackaged) {
        tray.setPackaged(true);
        trayRepository.save(tray);
        System.out.println("Tray " + trayId + " is now fully packaged.");
      }
    }
  }
}
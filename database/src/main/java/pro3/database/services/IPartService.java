package pro3.database.services;

import pro3.database.entities.Part;
import pro3.database.entities.Tray;
import pro3.shared_dtos.dtos.extra.PartType;

import java.util.Optional;

public interface IPartService
{
  Optional<Tray> findAvailableTray(PartType type, double weightRequired);
  Tray createNewTray(PartType type, double maxCapacity);
  Part registerPart(PartType type, int animalId, double weight, int trayId);
}

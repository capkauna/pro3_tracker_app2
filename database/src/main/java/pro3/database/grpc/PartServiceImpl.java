package pro3.database.grpc;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import pro3.database.entities.Part;
import pro3.database.entities.Tray;
import pro3.database.services.IPartService;
import pro3.shared_dtos.dtos.extra.PartType;
import slaughterhouse.assignment.grpc.*;

import java.util.Optional;

@GrpcService
public class PartServiceImpl extends PartServiceGrpc.PartServiceImplBase {

  private final IPartService partService;

  public PartServiceImpl(IPartService partService) {
    this.partService = partService;
  }

  @Override
  public void findAvailableTray(FindTrayRequest request, StreamObserver<TrayResponse> responseObserver) {
    try {
      PartType type = PartType.valueOf(request.getPartType());
      Optional<Tray> trayOpt = partService.findAvailableTray(type, request.getWeightRequired());

      if (trayOpt.isPresent()) {
        Tray tray = trayOpt.get();
        responseObserver.onNext(buildTrayResponse(tray));
      } else {
        // Return empty/default response if none found (Client handles creation)
        responseObserver.onNext(TrayResponse.newBuilder().setTrayId(-1).build());
      }
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(e);
    }
  }

  @Override
  public void createNewTray(CreateTrayRequest request, StreamObserver<TrayResponse> responseObserver) {
    try {
      PartType type = PartType.valueOf(request.getPartType());
      Tray tray = partService.createNewTray(type, request.getMaxCapacity());
      responseObserver.onNext(buildTrayResponse(tray));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(e);
    }
  }

  @Override
  public void registerPart(RegisterPartRequest request, StreamObserver<PartResponse> responseObserver) {
    try {
      Part part = partService.registerPart(
          PartType.valueOf(request.getPartType()),
          request.getAnimalId(),
          request.getWeight(),
          request.getTrayId()
      );

      PartResponse response = PartResponse.newBuilder()
          .setPartId(part.getId())
          .setTrayId(part.getTrayId())
          .build();

      responseObserver.onNext(response);
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(e);
    }
  }

  private TrayResponse buildTrayResponse(Tray tray) {
    return TrayResponse.newBuilder()
        .setTrayId(tray.getId())
        .setCurrentWeight(tray.getCurrentWeight())
        .setMaxCapacity(tray.getMaxWeightCapacity())
        .setPartType(tray.getType().name())
        .build();
  }
}
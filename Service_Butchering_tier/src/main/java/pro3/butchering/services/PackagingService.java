package pro3.butchering.services;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import slaughterhouse.assignment.grpc.*;

import java.util.List;

@Service
public class PackagingService {

  // Inject the stub for the ProductService (defined in internal.proto)
  @GrpcClient("database-service")
  private ProductServiceGrpc.ProductServiceBlockingStub productStub;

  public String createProduct(String category, String partType, List<Integer> partIds) {
    try {
      // Build the gRPC request
      RegisterProductRequest request = RegisterProductRequest.newBuilder()
          .setProductCategory(category) // "HALF_ANIMAL" or "SAME_TYPE"
          .setPartType(partType != null ? partType : "") // e.g. "Type1"
          .addAllPartIds(partIds)
          .build();

      // Send to Database Tier
      ProductResponse response = productStub.registerProduct(request);

      return "Success! Created Product ID: " + response.getProductId() +
          " containing " + response.getPartIdsCount() + " parts.";

    } catch (Exception e) {
      throw new RuntimeException("Packaging failed: " + e.getMessage());
    }
  }
}
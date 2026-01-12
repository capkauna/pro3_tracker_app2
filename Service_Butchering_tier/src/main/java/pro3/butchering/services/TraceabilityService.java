package pro3.butchering.services;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import slaughterhouse.assignment.grpc.*;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TraceabilityService {

  // Inject the stub for the TraceabilityService (defined in traceability.proto)
  @GrpcClient("database-service")
  private TraceabilityServiceGrpc.TraceabilityServiceBlockingStub traceabilityStub;

  // R1: Look up Animals by Product ID
  public List<String> getAnimalsInProduct(int productId) {
    ProductId request = ProductId.newBuilder().setId(productId).build();

    AnimalRegNoList response = traceabilityStub.getAnimalRegNosByProduct(request);

    return response.getRegNosList().stream()
        .map(AnimalRegNo::getRegNo)
        .collect(Collectors.toList());
  }

  // R2: Look up Products by Animal RegNo
  public List<String> getProductsFromAnimal(String regNo) {
    AnimalLookup request = AnimalLookup.newBuilder().setRegNo(regNo).build();

    ProductIdentifierList response = traceabilityStub.getProductsByAnimal(request);

    return response.getProductsList().stream()
        .map(prod -> "Product ID: " + prod.getProductId() + " (" + prod.getProductType() + ")")
        .collect(Collectors.toList());
  }
}
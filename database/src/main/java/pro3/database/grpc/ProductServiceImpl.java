package pro3.database.grpc;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import pro3.database.entities.Product;
import pro3.database.services.ProductService;
import slaughterhouse.assignment.grpc.*;

@GrpcService
public class ProductServiceImpl extends ProductServiceGrpc.ProductServiceImplBase {

  private final ProductService productService;

  public ProductServiceImpl(ProductService productService) {
    this.productService = productService;
  }

  @Override
  public void registerProduct(RegisterProductRequest request, StreamObserver<ProductResponse> responseObserver) {
    try {
      Product product = productService.registerProduct(
          request.getProductCategory(),
          request.getPartType(), // Can be empty if HalfAnimal
          request.getPartIdsList()
      );

      ProductResponse response = ProductResponse.newBuilder()
          .setProductId(product.getId())
          .addAllPartIds(request.getPartIdsList())
          .build();

      responseObserver.onNext(response);
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(io.grpc.Status.INTERNAL
          .withDescription(e.getMessage())
          .asRuntimeException());
    }
  }
}
package pro3.database.services;

import pro3.database.entities.Product;

import java.util.List;

public interface IProductService
{
  Product registerProduct(String category, String partTypeStr, List<Integer> partIds);
}

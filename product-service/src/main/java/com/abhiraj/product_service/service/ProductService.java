package com.abhiraj.product_service.service;

import com.abhiraj.product_service.dto.ProductRequest;
import com.abhiraj.product_service.dto.ProductResponse;
import com.abhiraj.product_service.entity.Product;
import com.abhiraj.product_service.exception.DuplicateProductSkuException;
import com.abhiraj.product_service.exception.ProductNotFoundException;
import com.abhiraj.product_service.repository.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@AllArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    @Transactional
    public ProductResponse createProduct(ProductRequest request){
        String sku = normalizeSku(request.getSku());
        if(productRepository.existsBySku(sku)){
            throw new DuplicateProductSkuException("Product with sku"+sku+"already exists");
        }
        Product product = new Product();
        product.setName(request.getName().trim());
        product.setSku(sku);
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        Product savedProd = productRepository.save(product);
        return mapToResponse(savedProd);
    }

    public ProductResponse getProductById(Long id){
        Product savedProd = productRepository.findById(id)
                    .orElseThrow(()-> new ProductNotFoundException("Product with id "+id+" is not found"));
        return mapToResponse(savedProd);
    }

    public List<ProductResponse> getAllProducts(){
        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request){
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product with id "+id+" not found"));

        String sku = normalizeSku(request.getSku());
        if(productRepository.existsBySkuAndIdNot(sku, id)){
            throw new DuplicateProductSkuException("Product with SKU "+ sku + " already exists");
        }
        product.setName(request.getName().trim());
        product.setSku(request.getSku());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        Product updatedProduct = productRepository.save(product);
        return mapToResponse(updatedProduct);
    }

    @Transactional
    public void deleteProduct(Long id){
        Product product = productRepository.findById(id)
                        .orElseThrow(()-> new ProductNotFoundException("Product with id " + id +" not found"));
        productRepository.deleteById(id);
    }

    private String normalizeSku(String sku){
        return sku.trim().toUpperCase(Locale.ROOT);
    }

    private ProductResponse mapToResponse(Product product){
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity()
        );
    }
}

package vn.kurisu.backend.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.kurisu.backend.dto.ProductRequest;
import vn.kurisu.backend.dto.ProductResponse;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request, String actorIdentifier);

    ProductResponse getProductById(Long id);

    ProductResponse updateProduct(Long id, ProductRequest request, String actorIdentifier);

    void deleteProduct(Long id, String actorIdentifier);

    Page<ProductResponse> listProducts(Pageable pageable);

    /** List products belonging to the authenticated seller */
    Page<ProductResponse> listMyProducts(String actorIdentifier, Pageable pageable);

    /** List products belonging to a specific seller */
    Page<ProductResponse> listProductsBySeller(Long sellerId, Pageable pageable);

    /** List products filtered by category */
    Page<ProductResponse> listProductsByCategory(Long categoryId, Pageable pageable);

    /** Search products by keyword (name / description) */
    Page<ProductResponse> searchProducts(String keyword, Pageable pageable);

    /** List products filtered by status (e.g. AVAILABLE, SOLD, PENDING) */
    Page<ProductResponse> listProductsByStatus(String status, Pageable pageable);
}
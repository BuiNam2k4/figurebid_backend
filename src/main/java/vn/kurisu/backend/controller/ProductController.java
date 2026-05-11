package vn.kurisu.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.kurisu.backend.dto.ApiResponse;
import vn.kurisu.backend.dto.ProductRequest;
import vn.kurisu.backend.dto.ProductResponse;
import vn.kurisu.backend.entity.User;
import vn.kurisu.backend.exception.UnauthorizedException;
import vn.kurisu.backend.service.ProductService;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // ==================== CREATE ====================

    /**
     * POST /api/v1/products
     * Create a new product listing (requires authentication).
     * The request body may include imageUrls (Cloudinary URLs).
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody ProductRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        ProductResponse response = productService.createProduct(request, requireAuthenticatedIdentifier(currentUser));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Product created successfully"));
    }

    // ==================== READ ====================

    /**
     * GET /api/v1/products/{id}
     * Get a single product by ID (public).
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        ProductResponse response = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Product fetched successfully"));
    }

    /**
     * GET /api/v1/products
     * List all products with pagination (public).
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> listProducts(
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        Page<ProductResponse> response = productService.listProducts(pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Product list fetched successfully"));
    }

    /**
     * GET /api/v1/products/my
     * List products belonging to the currently authenticated user.
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> listMyProducts(
            @AuthenticationPrincipal User currentUser,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        Page<ProductResponse> response = productService.listMyProducts(
                requireAuthenticatedIdentifier(currentUser), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "My products fetched successfully"));
    }

    /**
     * GET /api/v1/products/seller/{sellerId}
     * List products by a specific seller (public).
     */
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> listProductsBySeller(
            @PathVariable Long sellerId,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        Page<ProductResponse> response = productService.listProductsBySeller(sellerId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Seller products fetched successfully"));
    }

    /**
     * GET /api/v1/products/category/{categoryId}
     * List products by category (public).
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> listProductsByCategory(
            @PathVariable Long categoryId,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        Page<ProductResponse> response = productService.listProductsByCategory(categoryId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Category products fetched successfully"));
    }

    /**
     * GET /api/v1/products/search?keyword=xxx
     * Search products by keyword (public).
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> searchProducts(
            @RequestParam String keyword,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        Page<ProductResponse> response = productService.searchProducts(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Search results fetched successfully"));
    }

    /**
     * GET /api/v1/products/status/{status}
     * List products filtered by status (public).
     * Typical values: AVAILABLE, SOLD, PENDING
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> listProductsByStatus(
            @PathVariable String status,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        Page<ProductResponse> response = productService.listProductsByStatus(status.toUpperCase(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Products filtered by status fetched successfully"));
    }

    // ==================== UPDATE ====================

    /**
     * PUT /api/v1/products/{id}
     * Update a product (only owner or ADMIN).
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        ProductResponse response = productService.updateProduct(id, request, requireAuthenticatedIdentifier(currentUser));
        return ResponseEntity.ok(ApiResponse.success(response, "Product updated successfully"));
    }

    // ==================== DELETE ====================

    /**
     * DELETE /api/v1/products/{id}
     * Delete a product (only owner or ADMIN).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser
    ) {
        productService.deleteProduct(id, requireAuthenticatedIdentifier(currentUser));
        return ResponseEntity.ok(ApiResponse.success("Product deleted successfully"));
    }

    // ---------- private helpers ----------

    private String requireAuthenticatedIdentifier(User currentUser) {
        if (currentUser == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return currentUser.getUsername();
    }
}
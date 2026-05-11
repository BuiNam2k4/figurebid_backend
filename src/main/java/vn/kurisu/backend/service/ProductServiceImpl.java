package vn.kurisu.backend.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.kurisu.backend.dto.ProductRequest;
import vn.kurisu.backend.dto.ProductResponse;
import vn.kurisu.backend.entity.Category;
import vn.kurisu.backend.entity.Product;
import vn.kurisu.backend.entity.ProductImage;
import vn.kurisu.backend.entity.User;
import vn.kurisu.backend.exception.ResourceNotFoundException;
import vn.kurisu.backend.exception.UnauthorizedException;
import vn.kurisu.backend.mapper.ProductMapper;
import vn.kurisu.backend.repository.CategoryRepository;
import vn.kurisu.backend.repository.ProductRepository;
import vn.kurisu.backend.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ProductMapper productMapper;

    @Override
    public ProductResponse createProduct(ProductRequest request, String actorIdentifier) {
        User actor = getUserByIdentifier(actorIdentifier);
        Category category = getCategoryById(request.getCategoryId());

        Product product = productMapper.toEntity(request, category, actor);
        attachImages(product, request.getImageUrls());

        Product savedProduct = productRepository.save(product);

        log.debug("Created product id={} by user={}", savedProduct.getId(), actorIdentifier);
        return productMapper.toResponse(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = getProductEntityById(id);
        return productMapper.toResponse(product);
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request, String actorIdentifier) {
        User actor = getUserByIdentifier(actorIdentifier);
        Product product = getProductEntityById(id);

        validateOwnershipOrAdmin(actor, product);
        Category category = getCategoryById(request.getCategoryId());

        productMapper.updateEntity(request, category, product);

        // Replace images if new ones are provided
        if (request.getImageUrls() != null) {
            product.clearImages();
            attachImages(product, request.getImageUrls());
        }

        Product updatedProduct = productRepository.save(product);

        log.debug("Updated product id={} by user={}", id, actorIdentifier);
        return productMapper.toResponse(updatedProduct);
    }

    @Override
    public void deleteProduct(Long id, String actorIdentifier) {
        User actor = getUserByIdentifier(actorIdentifier);
        Product product = getProductEntityById(id);

        validateOwnershipOrAdmin(actor, product);
        productRepository.delete(product);

        log.debug("Deleted product id={} by user={}", id, actorIdentifier);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> listProducts(Pageable pageable) {
        return productRepository.findAll(pageable).map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> listMyProducts(String actorIdentifier, Pageable pageable) {
        User actor = getUserByIdentifier(actorIdentifier);
        return productRepository.findBySellerId(actor.getId(), pageable).map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> listProductsBySeller(Long sellerId, Pageable pageable) {
        return productRepository.findBySellerId(sellerId, pageable).map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> listProductsByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryId(categoryId, pageable).map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(String keyword, Pageable pageable) {
        return productRepository.searchByKeyword(keyword, pageable).map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> listProductsByStatus(String status, Pageable pageable) {
        return productRepository.findByStatus(status, pageable).map(productMapper::toResponse);
    }

    // ---------- private helpers ----------

    private void attachImages(Product product, List<String> imageUrls) {
        if (imageUrls == null || imageUrls.isEmpty()) {
            return;
        }

        for (int i = 0; i < imageUrls.size(); i++) {
            ProductImage image = ProductImage.builder()
                    .imageUrl(imageUrls.get(i))
                    .isMain(i == 0)  // first image is the main/thumbnail
                    .build();
            product.addImage(image);
        }
    }

    private User getUserByIdentifier(String identifier) {
        return userRepository.findByUsernameOrEmail(identifier, identifier)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found"));
    }

    private Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    private Product getProductEntityById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    private void validateOwnershipOrAdmin(User actor, Product product) {
        boolean isOwner = product.getSeller().getId().equals(actor.getId());
        boolean isAdmin = actor.hasRole("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException("You are not allowed to modify this product");
        }
    }
}
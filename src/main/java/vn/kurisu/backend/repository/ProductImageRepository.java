package vn.kurisu.backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.kurisu.backend.entity.ProductImage;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    List<ProductImage> findByProductId(Long productId);

    void deleteByProductId(Long productId);
}

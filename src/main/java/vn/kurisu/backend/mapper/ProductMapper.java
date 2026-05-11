package vn.kurisu.backend.mapper;

import java.util.Collections;
import java.util.List;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import vn.kurisu.backend.dto.ProductRequest;
import vn.kurisu.backend.dto.ProductResponse;
import vn.kurisu.backend.entity.Category;
import vn.kurisu.backend.entity.Product;
import vn.kurisu.backend.entity.ProductImage;
import vn.kurisu.backend.entity.User;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "name", source = "request.name")
    @Mapping(target = "description", source = "request.description")
    @Mapping(target = "basePrice", source = "request.basePrice")
    @Mapping(target = "condition", source = "request.condition")
    @Mapping(target = "status", source = "request.status")
    @Mapping(target = "scale", source = "request.scale")
    @Mapping(target = "height", source = "request.height")
    @Mapping(target = "material", source = "request.material")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "seller", source = "seller")
    Product toEntity(ProductRequest request, Category category, User seller);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "name", source = "request.name")
    @Mapping(target = "description", source = "request.description")
    @Mapping(target = "basePrice", source = "request.basePrice")
    @Mapping(target = "condition", source = "request.condition")
    @Mapping(target = "status", source = "request.status")
    @Mapping(target = "scale", source = "request.scale")
    @Mapping(target = "height", source = "request.height")
    @Mapping(target = "material", source = "request.material")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "seller", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(ProductRequest request, Category category, @MappingTarget Product entity);

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "sellerId", source = "seller.id")
    @Mapping(target = "sellerUsername", source = "seller.username")
    @Mapping(target = "sellerEmail", source = "seller.email")
    @Mapping(target = "imageUrls", source = "images", qualifiedByName = "imagesToUrls")
    @Mapping(target = "mainImageUrl", source = "images", qualifiedByName = "imagesToMainUrl")
    ProductResponse toResponse(Product product);

    @Named("imagesToUrls")
    default List<String> imagesToUrls(List<ProductImage> images) {
        if (images == null || images.isEmpty()) {
            return Collections.emptyList();
        }
        return images.stream()
                .map(ProductImage::getImageUrl)
                .toList();
    }

    @Named("imagesToMainUrl")
    default String imagesToMainUrl(List<ProductImage> images) {
        if (images == null || images.isEmpty()) {
            return null;
        }
        return images.stream()
                .filter(ProductImage::isMain)
                .findFirst()
                .map(ProductImage::getImageUrl)
                .orElse(images.get(0).getImageUrl());
    }
}
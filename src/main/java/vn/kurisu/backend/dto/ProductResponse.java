package vn.kurisu.backend.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {

    private Long id;
    private String name;
    private String description;
    private BigDecimal basePrice;
    private String condition;
    private String scale;
    private Double height;
    private String material;
    private String status;
    private Long categoryId;
    private String categoryName;
    private Long sellerId;
    private String sellerUsername;
    private String sellerEmail;
    private List<String> imageUrls;
    private String mainImageUrl;
    private Instant createdAt;
    private Instant updatedAt;
}
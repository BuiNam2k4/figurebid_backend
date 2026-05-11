package vn.kurisu.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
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
public class ProductRequest {

    @NotBlank
    @Size(max = 180)
    private String name;

    @NotBlank
    @Size(max = 5000)
    private String description;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal basePrice;

    private String scale;
    private Double height;
    private String material;

    @NotBlank
    @Size(max = 50)
    private String condition;

    @NotBlank
    @Size(max = 30)
    private String status;

    @NotNull
    private Long categoryId;

    /**
     * List of Cloudinary image URLs.
     * The first URL is treated as the main image.
     */
    private List<String> imageUrls;
}
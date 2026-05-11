package vn.kurisu.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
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
public class AuctionRequest {

    @NotNull
    private Long productId;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal startPrice;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal stepPrice;

    @NotNull
    private Instant startTime;

    @NotNull
    private Instant endTime;

    /**
     * Optional status override for update flow.
     * Current business rule supports manual change to CANCELLED.
     */
    private String status;
}

package vn.kurisu.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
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
public class BidRequest {

    @NotNull
    private Long auctionId;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal bidAmount;
}

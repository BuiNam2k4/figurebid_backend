package vn.kurisu.backend.dto;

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
public class AuctionResponse {

    private Long id;

    private Long productId;
    private String productName;

    private Long sellerId;
    private String sellerUsername;

    private BigDecimal startPrice;
    private BigDecimal currentPrice;
    private BigDecimal stepPrice;

    private Instant startTime;
    private Instant endTime;

    private String status;

    private long totalBids;
}

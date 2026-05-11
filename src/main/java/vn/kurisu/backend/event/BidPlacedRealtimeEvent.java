package vn.kurisu.backend.event;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidPlacedRealtimeEvent {

    private Long auctionId;
    private Long bidId;
    private Long userId;
    private String username;

    private BigDecimal bidAmount;
    private Instant bidTime;

    private BigDecimal currentPrice;
    private long totalBids;
    private String status;
}

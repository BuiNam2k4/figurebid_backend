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
public class BidResponse {

    private Long id;

    private Long auctionId;
    private Long userId;
    private String username;

    private BigDecimal bidAmount;
    private Instant bidTime;
}

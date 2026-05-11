package vn.kurisu.backend.controller;

import jakarta.validation.Valid;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;
import vn.kurisu.backend.dto.BidRequest;
import vn.kurisu.backend.dto.WebSocketBidRequest;
import vn.kurisu.backend.exception.UnauthorizedException;
import vn.kurisu.backend.service.BidService;

@Controller
@RequiredArgsConstructor
public class BidWebSocketController {

    private final BidService bidService;

    @MessageMapping("/auctions/{auctionId}/bids.place")
    public void placeBid(
            @DestinationVariable Long auctionId,
            @Valid WebSocketBidRequest request,
            Principal principal
    ) {
        BidRequest bidRequest = BidRequest.builder()
                .auctionId(auctionId)
                .bidAmount(request.getBidAmount())
                .build();

        bidService.placeBid(bidRequest, requireAuthenticatedIdentifier(principal));
    }

    private String requireAuthenticatedIdentifier(Principal principal) {
        if (principal == null || principal.getName() == null || principal.getName().isBlank()) {
            throw new UnauthorizedException("Authentication required");
        }
        return principal.getName();
    }
}

package vn.kurisu.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import vn.kurisu.backend.configuration.WebSocketProperties;
import vn.kurisu.backend.event.BidPlacedRealtimeEvent;

@Slf4j
@Component
@RequiredArgsConstructor
public class BidRealtimeEventListener {

    private static final String AUCTION_BIDS_TOPIC_TEMPLATE = "/auctions/%d/bids";

    private final SimpMessagingTemplate messagingTemplate;
    private final WebSocketProperties webSocketProperties;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBidPlaced(BidPlacedRealtimeEvent event) {
        String destination = buildDestination(event.getAuctionId());
        messagingTemplate.convertAndSend(destination, event);

        log.debug("Published realtime bid event auction={} bid={} destination={}",
                event.getAuctionId(), event.getBidId(), destination);
    }

    private String buildDestination(Long auctionId) {
        return webSocketProperties.getTopicPrefix() + AUCTION_BIDS_TOPIC_TEMPLATE.formatted(auctionId);
    }
}

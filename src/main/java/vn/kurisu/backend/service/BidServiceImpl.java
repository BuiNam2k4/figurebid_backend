package vn.kurisu.backend.service;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.kurisu.backend.dto.BidRequest;
import vn.kurisu.backend.dto.BidResponse;
import vn.kurisu.backend.entity.Auction;
import vn.kurisu.backend.entity.Bid;
import vn.kurisu.backend.entity.User;
import vn.kurisu.backend.event.BidPlacedRealtimeEvent;
import vn.kurisu.backend.exception.BusinessLogicException;
import vn.kurisu.backend.exception.ResourceNotFoundException;
import vn.kurisu.backend.exception.UnauthorizedException;
import vn.kurisu.backend.mapper.BidMapper;
import vn.kurisu.backend.repository.AuctionRepository;
import vn.kurisu.backend.repository.BidRepository;
import vn.kurisu.backend.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BidServiceImpl implements BidService {

    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_ENDED = "ENDED";
    private static final String STATUS_SCHEDULED = "SCHEDULED";

    private final AuctionRepository auctionRepository;
    private final BidRepository bidRepository;
    private final UserRepository userRepository;
    private final BidMapper bidMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public BidResponse placeBid(BidRequest request, String actorIdentifier) {
        User actor = getUserByIdentifier(actorIdentifier);

        // Pessimistic lock: tranh 2 request cung update currentPrice cung luc.
        Auction auction = auctionRepository.findByIdForUpdate(request.getAuctionId())
                .orElseThrow(() -> new ResourceNotFoundException("Auction not found with id: " + request.getAuctionId()));

        auction = refreshAuctionStatusIfNeeded(auction);

        validateBidEligibility(actor, auction);

        BigDecimal minimumBid = calculateMinimumBid(auction);
        if (request.getBidAmount().compareTo(minimumBid) < 0) {
            throw new BusinessLogicException("Bid amount must be at least: " + minimumBid);
        }

        Bid bid = bidMapper.toEntity(request, auction, actor);
        Bid savedBid = bidRepository.save(bid);

        // Gia hien tai cua auction luon la gia bid cao nhat moi nhat hop le.
        auction.setCurrentPrice(savedBid.getBidAmount());
        auctionRepository.save(auction);

        long totalBids = bidRepository.countByAuctionId(auction.getId());
        eventPublisher.publishEvent(BidPlacedRealtimeEvent.builder()
            .auctionId(auction.getId())
            .bidId(savedBid.getId())
            .userId(actor.getId())
            .username(actor.getUsername())
            .bidAmount(savedBid.getBidAmount())
            .bidTime(savedBid.getBidTime())
            .currentPrice(auction.getCurrentPrice())
            .totalBids(totalBids)
            .status(auction.getStatus())
            .build());

        log.debug("Placed bid id={} auction={} user={} amount={}",
                savedBid.getId(), auction.getId(), actor.getUsername(), savedBid.getBidAmount());

        return bidMapper.toResponse(savedBid);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BidResponse> listBidsByAuction(Long auctionId, Pageable pageable) {
        if (!auctionRepository.existsById(auctionId)) {
            throw new ResourceNotFoundException("Auction not found with id: " + auctionId);
        }

        return bidRepository.findByAuctionId(auctionId, pageable)
                .map(bidMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BidResponse> listMyBids(String actorIdentifier, Pageable pageable) {
        User actor = getUserByIdentifier(actorIdentifier);
        return bidRepository.findByUserId(actor.getId(), pageable)
                .map(bidMapper::toResponse);
    }

    // ---------- private helpers ----------

    private User getUserByIdentifier(String identifier) {
        return userRepository.findByUsernameOrEmail(identifier, identifier)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found"));
    }

    private Auction refreshAuctionStatusIfNeeded(Auction auction) {
        String currentStatus = normalizeStatus(auction.getStatus());
        Instant now = Instant.now();

        // ACTIVE co the duoc bat tay thu cong, giu nguyen den khi het han.
        if (STATUS_ACTIVE.equals(currentStatus) && now.isBefore(auction.getEndTime())) {
            return auction;
        }

        String expectedStatus = resolveStatusByTime(auction.getStartTime(), auction.getEndTime(), now);

        if (currentStatus.equals(expectedStatus)) {
            return auction;
        }

        auction.setStatus(expectedStatus);
        return auctionRepository.save(auction);
    }

    private String resolveStatusByTime(Instant startTime, Instant endTime, Instant now) {
        if (now.isBefore(startTime)) {
            return STATUS_SCHEDULED;
        }
        if (!now.isBefore(endTime)) {
            return STATUS_ENDED;
        }
        return STATUS_ACTIVE;
    }

    private void validateBidEligibility(User actor, Auction auction) {
        // Seller khong duoc tu bid vao chinh san pham cua minh.
        if (auction.getProduct().getSeller().getId().equals(actor.getId())) {
            throw new BusinessLogicException("Seller cannot bid on their own auction");
        }

        String status = normalizeStatus(auction.getStatus());
        if (!STATUS_ACTIVE.equals(status)) {
            throw new BusinessLogicException("Auction is not active for bidding");
        }
    }

    /**
     * Rule dat gia:
     * - Neu chua co bid: cho phep dat tu startPrice.
     * - Neu da co bid: phai >= (gia cao nhat hien tai + stepPrice).
     */
    private BigDecimal calculateMinimumBid(Auction auction) {
        return bidRepository.findTopByAuctionIdOrderByBidAmountDescBidTimeAsc(auction.getId())
                .map(topBid -> topBid.getBidAmount().add(auction.getStepPrice()))
                .orElse(auction.getStartPrice());
    }

    private String normalizeStatus(String status) {
        return String.valueOf(status).trim().toUpperCase();
    }
}

package vn.kurisu.backend.service;

import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.kurisu.backend.dto.AuctionRequest;
import vn.kurisu.backend.dto.AuctionResponse;
import vn.kurisu.backend.entity.Auction;
import vn.kurisu.backend.entity.Product;
import vn.kurisu.backend.entity.User;
import vn.kurisu.backend.exception.BusinessLogicException;
import vn.kurisu.backend.exception.ResourceNotFoundException;
import vn.kurisu.backend.exception.UnauthorizedException;
import vn.kurisu.backend.mapper.AuctionMapper;
import vn.kurisu.backend.repository.AuctionRepository;
import vn.kurisu.backend.repository.BidRepository;
import vn.kurisu.backend.repository.ProductRepository;
import vn.kurisu.backend.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuctionServiceImpl implements AuctionService {

    private static final String STATUS_SCHEDULED = "SCHEDULED";
    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_ENDED = "ENDED";
    private static final String STATUS_CANCELLED = "CANCELLED";

    private final AuctionRepository auctionRepository;
    private final BidRepository bidRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final AuctionMapper auctionMapper;

    @Override
    public AuctionResponse createAuction(AuctionRequest request, String actorIdentifier) {
        User actor = getUserByIdentifier(actorIdentifier);
        Product product = getProductById(request.getProductId());

        // Chi owner cua product (hoac ADMIN) moi duoc mo phien dau gia.
        validateOwnershipOrAdmin(actor, product);

        if (auctionRepository.existsByProductId(product.getId())) {
            throw new BusinessLogicException("An auction already exists for this product");
        }

        validateTimeWindow(request.getStartTime(), request.getEndTime());

        Auction auction = auctionMapper.toEntity(request, product);
        auction.setCurrentPrice(request.getStartPrice());
        auction.setStatus(resolveStatusByTime(request.getStartTime(), request.getEndTime(), Instant.now()));

        Auction savedAuction = auctionRepository.save(auction);
        log.debug("Created auction id={} for product={} by user={}",
                savedAuction.getId(), product.getId(), actorIdentifier);

        return toResponseWithComputedStatus(savedAuction);
    }

    @Override
    @Transactional(readOnly = true)
    public AuctionResponse getAuctionById(Long id) {
        Auction auction = getAuctionEntityById(id);
        return toResponseWithComputedStatus(auction);
    }

    @Override
    @Transactional(readOnly = true)
    public AuctionResponse getAuctionByProductId(Long productId) {
        Auction auction = auctionRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Auction not found for product id: " + productId));
        return toResponseWithComputedStatus(auction);
    }

    @Override
    public AuctionResponse updateAuction(Long id, AuctionRequest request, String actorIdentifier) {
        User actor = getUserByIdentifier(actorIdentifier);
        Auction auction = getAuctionEntityById(id);

        auction = refreshStatusIfNeeded(auction);

        // Khong cho cap nhat neu phien da ket thuc / huy.
        String currentStatus = normalizeStatus(auction.getStatus());
        if (STATUS_ENDED.equals(currentStatus) || STATUS_CANCELLED.equals(currentStatus)) {
            throw new BusinessLogicException("Only scheduled/active auctions can be updated");
        }

        validateOwnershipOrAdmin(actor, auction.getProduct());

        if (!auction.getProduct().getId().equals(request.getProductId())) {
            throw new BusinessLogicException("Changing product of an existing auction is not supported");
        }

        String requestedStatus = normalizeOptionalStatus(request.getStatus());
        boolean isManualCancelRequested = STATUS_CANCELLED.equals(requestedStatus);
        boolean isManualActiveRequested = STATUS_ACTIVE.equals(requestedStatus);

        if (requestedStatus != null && !isManualCancelRequested && !isManualActiveRequested) {
            throw new BusinessLogicException("Only ACTIVE or CANCELLED is supported for manual status update");
        }

        validateTimeWindow(request.getStartTime(), request.getEndTime());

        boolean hasBids = bidRepository.existsByAuctionId(auction.getId());

        // De dam bao cong bang, sau khi co bid thi khong cho doi gia khoi diem/buoc gia.
        if (hasBids && isPricingChanged(auction, request)) {
            throw new BusinessLogicException("Cannot change startPrice/stepPrice after bids have been placed");
        }

        auction.setStartPrice(request.getStartPrice());
        auction.setStepPrice(request.getStepPrice());
        auction.setStartTime(request.getStartTime());
        auction.setEndTime(request.getEndTime());

        // Neu chua co bid thi currentPrice reset theo startPrice moi.
        if (!hasBids) {
            auction.setCurrentPrice(request.getStartPrice());
        } else if (auction.getCurrentPrice().compareTo(request.getStartPrice()) < 0) {
            throw new BusinessLogicException("startPrice cannot be greater than current highest bid");
        }

        if (isManualCancelRequested) {
            auction.setStatus(STATUS_CANCELLED);
        } else if (isManualActiveRequested) {
            auction.setStatus(STATUS_ACTIVE);
        } else {
            auction.setStatus(resolveStatusByTime(auction.getStartTime(), auction.getEndTime(), Instant.now()));
        }

        Auction updatedAuction = auctionRepository.save(auction);
        log.debug("Updated auction id={} by user={}", id, actorIdentifier);

        return toResponseWithComputedStatus(updatedAuction);
    }

    @Override
    public void deleteAuction(Long id, String actorIdentifier) {
        User actor = getUserByIdentifier(actorIdentifier);
        Auction auction = getAuctionEntityById(id);

        validateOwnershipOrAdmin(actor, auction.getProduct());

        // Tranh xoa phien da co lich su bid de giu toan ven du lieu.
        if (bidRepository.existsByAuctionId(id)) {
            throw new BusinessLogicException("Cannot delete auction that already has bids");
        }

        auctionRepository.delete(auction);
        log.debug("Deleted auction id={} by user={}", id, actorIdentifier);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuctionResponse> listAuctions(Pageable pageable) {
        return auctionRepository.findAll(pageable)
                .map(this::toResponseWithComputedStatus);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuctionResponse> listAuctionsByStatus(String status, Pageable pageable) {
        String normalizedStatus = normalizeStatus(status);

        Instant now = Instant.now();

        return switch (normalizedStatus) {
            case STATUS_SCHEDULED -> auctionRepository.findScheduledAuctions(now, pageable)
                .map(this::toResponseWithComputedStatus);
            case STATUS_ACTIVE -> auctionRepository.findActiveAuctions(now, pageable)
                .map(this::toResponseWithComputedStatus);
            case STATUS_ENDED -> auctionRepository.findEndedAuctions(now, pageable)
                .map(this::toResponseWithComputedStatus);
            case STATUS_CANCELLED -> auctionRepository.findByStatus(STATUS_CANCELLED, pageable)
                .map(this::toResponseWithComputedStatus);
            default -> throw new BusinessLogicException("Unsupported auction status: " + status);
        };
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuctionResponse> listMyAuctions(String actorIdentifier, Pageable pageable) {
        User actor = getUserByIdentifier(actorIdentifier);

        return auctionRepository.findByProduct_Seller_Id(actor.getId(), pageable)
                .map(this::toResponseWithComputedStatus);
    }

    // ---------- private helpers ----------

    private AuctionResponse toResponseWithComputedStatus(Auction auction) {
        long totalBids = bidRepository.countByAuctionId(auction.getId());

        AuctionResponse response = auctionMapper.toResponse(auction, totalBids);

        response.setStatus(resolveStatusForRuntime(auction, Instant.now()));

        return response;
    }

    /**
     * Dong bo status theo thoi gian thuc de tranh du lieu stale.
     */
    private Auction refreshStatusIfNeeded(Auction auction) {
        String currentStatus = normalizeStatus(auction.getStatus());
        Instant now = Instant.now();

        // Neu auction da huy thi giu nguyen, khong auto doi.
        if (STATUS_CANCELLED.equals(currentStatus)) {
            return auction;
        }

        // ACTIVE duoc phep bat tay thu cong va duoc giu nguyen den khi het han.
        if (STATUS_ACTIVE.equals(currentStatus) && now.isBefore(auction.getEndTime())) {
            return auction;
        }

        String expectedStatus = resolveStatusByTime(auction.getStartTime(), auction.getEndTime(), now);
        if (expectedStatus.equals(currentStatus)) {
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

    private void validateTimeWindow(Instant startTime, Instant endTime) {
        if (!endTime.isAfter(startTime)) {
            throw new BusinessLogicException("endTime must be after startTime");
        }
        if (!endTime.isAfter(Instant.now())) {
            throw new BusinessLogicException("endTime must be in the future");
        }
    }

    private boolean isPricingChanged(Auction auction, AuctionRequest request) {
        return auction.getStartPrice().compareTo(request.getStartPrice()) != 0
                || auction.getStepPrice().compareTo(request.getStepPrice()) != 0;
    }

    private User getUserByIdentifier(String identifier) {
        return userRepository.findByUsernameOrEmail(identifier, identifier)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found"));
    }

    private Product getProductById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
    }

    private Auction getAuctionEntityById(Long auctionId) {
        return auctionRepository.findById(auctionId)
                .orElseThrow(() -> new ResourceNotFoundException("Auction not found with id: " + auctionId));
    }

    private void validateOwnershipOrAdmin(User actor, Product product) {
        boolean isOwner = product.getSeller().getId().equals(actor.getId());
        boolean isAdmin = actor.hasRole("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException("You are not allowed to modify this auction");
        }
    }

    private String normalizeStatus(String status) {
        return String.valueOf(status).trim().toUpperCase();
    }

    private String normalizeOptionalStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }

        return normalizeStatus(status);
    }

    private String resolveStatusForRuntime(Auction auction, Instant now) {
        String currentStatus = normalizeStatus(auction.getStatus());

        if (STATUS_CANCELLED.equals(currentStatus)) {
            return STATUS_CANCELLED;
        }

        if (STATUS_ACTIVE.equals(currentStatus) && now.isBefore(auction.getEndTime())) {
            return STATUS_ACTIVE;
        }

        return resolveStatusByTime(auction.getStartTime(), auction.getEndTime(), now);
    }
}

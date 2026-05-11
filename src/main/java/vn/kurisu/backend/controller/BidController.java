package vn.kurisu.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.kurisu.backend.dto.ApiResponse;
import vn.kurisu.backend.dto.BidRequest;
import vn.kurisu.backend.dto.BidResponse;
import vn.kurisu.backend.entity.User;
import vn.kurisu.backend.exception.UnauthorizedException;
import vn.kurisu.backend.service.BidService;

@RestController
@RequestMapping("/api/v1/bids")
@RequiredArgsConstructor
public class BidController {

    private final BidService bidService;

    /**
     * POST /api/v1/bids
     * Dat gia cho 1 auction (can dang nhap).
     */
    @PostMapping
    public ResponseEntity<ApiResponse<BidResponse>> placeBid(
            @Valid @RequestBody BidRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        BidResponse response = bidService.placeBid(request, requireAuthenticatedIdentifier(currentUser));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Bid placed successfully"));
    }

    /**
     * GET /api/v1/bids/auction/{auctionId}
     * Lich su bid cua 1 auction (public).
     */
    @GetMapping("/auction/{auctionId}")
    public ResponseEntity<ApiResponse<Page<BidResponse>>> listBidsByAuction(
            @PathVariable Long auctionId,
            @PageableDefault(size = 20, sort = "bidTime", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        Page<BidResponse> response = bidService.listBidsByAuction(auctionId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Bid list fetched successfully"));
    }

    /**
     * GET /api/v1/bids/my
     * Danh sach bid cua user dang dang nhap.
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<Page<BidResponse>>> listMyBids(
            @AuthenticationPrincipal User currentUser,
            @PageableDefault(size = 20, sort = "bidTime", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        Page<BidResponse> response = bidService.listMyBids(requireAuthenticatedIdentifier(currentUser), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "My bids fetched successfully"));
    }

    private String requireAuthenticatedIdentifier(User currentUser) {
        if (currentUser == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return currentUser.getUsername();
    }
}

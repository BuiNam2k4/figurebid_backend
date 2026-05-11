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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.kurisu.backend.dto.ApiResponse;
import vn.kurisu.backend.dto.AuctionRequest;
import vn.kurisu.backend.dto.AuctionResponse;
import vn.kurisu.backend.entity.User;
import vn.kurisu.backend.exception.UnauthorizedException;
import vn.kurisu.backend.service.AuctionService;

@RestController
@RequestMapping("/api/v1/auctions")
@RequiredArgsConstructor
public class AuctionController {

    private final AuctionService auctionService;

    /**
     * POST /api/v1/auctions
     * Tao phien dau gia moi cho mot product.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<AuctionResponse>> createAuction(
            @Valid @RequestBody AuctionRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        AuctionResponse response = auctionService.createAuction(request, requireAuthenticatedIdentifier(currentUser));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Auction created successfully"));
    }

    /**
     * GET /api/v1/auctions/{id}
     * Lay chi tiet 1 phien dau gia (public).
     */
    @GetMapping("/{id:\\d+}")
    public ResponseEntity<ApiResponse<AuctionResponse>> getAuctionById(@PathVariable Long id) {
        AuctionResponse response = auctionService.getAuctionById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Auction fetched successfully"));
    }

    /**
     * GET /api/v1/auctions/product/{productId}
     * Tim auction theo product.
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<AuctionResponse>> getAuctionByProductId(@PathVariable Long productId) {
        AuctionResponse response = auctionService.getAuctionByProductId(productId);
        return ResponseEntity.ok(ApiResponse.success(response, "Auction fetched successfully"));
    }

    /**
     * GET /api/v1/auctions
     * Danh sach auction phan trang (public).
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<AuctionResponse>>> listAuctions(
            @PageableDefault(size = 10, sort = "startTime", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        Page<AuctionResponse> response = auctionService.listAuctions(pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Auction list fetched successfully"));
    }

    /**
     * GET /api/v1/auctions/status/{status}
     * Loc auction theo status (SCHEDULED, ACTIVE, ENDED...).
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<Page<AuctionResponse>>> listAuctionsByStatus(
            @PathVariable String status,
            @PageableDefault(size = 10, sort = "startTime", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        Page<AuctionResponse> response = auctionService.listAuctionsByStatus(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Auction list fetched successfully"));
    }

        /**
         * GET /api/v1/auctions/my
         * Danh sach auction cua user dang dang nhap.
         */
        @GetMapping("/my")
        public ResponseEntity<ApiResponse<Page<AuctionResponse>>> listMyAuctions(
            @AuthenticationPrincipal User currentUser,
            @PageableDefault(size = 20, sort = "startTime", direction = Sort.Direction.DESC)
            Pageable pageable
        ) {
        Page<AuctionResponse> response = auctionService.listMyAuctions(
            requireAuthenticatedIdentifier(currentUser),
            pageable
        );
        return ResponseEntity.ok(ApiResponse.success(response, "My auctions fetched successfully"));
        }

    /**
     * PUT /api/v1/auctions/{id}
     * Cap nhat auction (owner hoac ADMIN).
     */
    @PutMapping("/{id:\\d+}")
    public ResponseEntity<ApiResponse<AuctionResponse>> updateAuction(
            @PathVariable Long id,
            @Valid @RequestBody AuctionRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        AuctionResponse response = auctionService.updateAuction(id, request, requireAuthenticatedIdentifier(currentUser));
        return ResponseEntity.ok(ApiResponse.success(response, "Auction updated successfully"));
    }

    /**
     * DELETE /api/v1/auctions/{id}
     * Xoa auction (owner hoac ADMIN). Chi xoa khi chua co bid.
     */
    @DeleteMapping("/{id:\\d+}")
    public ResponseEntity<ApiResponse<Void>> deleteAuction(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser
    ) {
        auctionService.deleteAuction(id, requireAuthenticatedIdentifier(currentUser));
        return ResponseEntity.ok(ApiResponse.success("Auction deleted successfully"));
    }

    private String requireAuthenticatedIdentifier(User currentUser) {
        if (currentUser == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return currentUser.getUsername();
    }
}

package vn.kurisu.backend.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.kurisu.backend.dto.AuctionRequest;
import vn.kurisu.backend.dto.AuctionResponse;

public interface AuctionService {

    AuctionResponse createAuction(AuctionRequest request, String actorIdentifier);

    AuctionResponse getAuctionById(Long id);

    AuctionResponse getAuctionByProductId(Long productId);

    AuctionResponse updateAuction(Long id, AuctionRequest request, String actorIdentifier);

    void deleteAuction(Long id, String actorIdentifier);

    Page<AuctionResponse> listAuctions(Pageable pageable);

    Page<AuctionResponse> listAuctionsByStatus(String status, Pageable pageable);

    Page<AuctionResponse> listMyAuctions(String actorIdentifier, Pageable pageable);
}

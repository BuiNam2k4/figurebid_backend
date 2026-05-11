package vn.kurisu.backend.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.kurisu.backend.dto.BidRequest;
import vn.kurisu.backend.dto.BidResponse;

public interface BidService {

    BidResponse placeBid(BidRequest request, String actorIdentifier);

    Page<BidResponse> listBidsByAuction(Long auctionId, Pageable pageable);

    Page<BidResponse> listMyBids(String actorIdentifier, Pageable pageable);
}

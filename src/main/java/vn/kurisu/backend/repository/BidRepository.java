package vn.kurisu.backend.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.kurisu.backend.entity.Bid;

public interface BidRepository extends JpaRepository<Bid, Long> {

	Page<Bid> findByAuctionId(Long auctionId, Pageable pageable);

	Page<Bid> findByUserId(Long userId, Pageable pageable);

	long countByAuctionId(Long auctionId);

	boolean existsByAuctionId(Long auctionId);

	Optional<Bid> findTopByAuctionIdOrderByBidAmountDescBidTimeAsc(Long auctionId);
}

package vn.kurisu.backend.repository;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.kurisu.backend.entity.Auction;

public interface AuctionRepository extends JpaRepository<Auction, Long> {

	Optional<Auction> findByProductId(Long productId);

	boolean existsByProductId(Long productId);

	Page<Auction> findByStatus(String status, Pageable pageable);

	Page<Auction> findByProduct_Seller_Id(Long sellerId, Pageable pageable);

	@Query("SELECT a FROM Auction a WHERE a.startTime > :now AND UPPER(a.status) <> 'CANCELLED'")
	Page<Auction> findScheduledAuctions(@Param("now") Instant now, Pageable pageable);

	@Query("SELECT a FROM Auction a WHERE a.startTime <= :now AND a.endTime > :now AND UPPER(a.status) <> 'CANCELLED'")
	Page<Auction> findActiveAuctions(@Param("now") Instant now, Pageable pageable);

	@Query("SELECT a FROM Auction a WHERE a.endTime <= :now AND UPPER(a.status) <> 'CANCELLED'")
	Page<Auction> findEndedAuctions(@Param("now") Instant now, Pageable pageable);

	/**
	 * Lock row while placing bid to avoid concurrent updates on currentPrice.
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT a FROM Auction a WHERE a.id = :id")
	Optional<Auction> findByIdForUpdate(@Param("id") Long id);
}

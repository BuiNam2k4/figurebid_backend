package vn.kurisu.backend.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.kurisu.backend.entity.News;

public interface NewsRepository extends JpaRepository<News, Long> {

    Optional<News> findBySlug(String slug);

    boolean existsBySlug(String slug);

    Page<News> findByStatus(String status, Pageable pageable);

    @Query("""
	    select n
	    from News n
	    where lower(n.title) like lower(concat('%', :keyword, '%'))
	       or lower(n.summary) like lower(concat('%', :keyword, '%'))
	       or lower(n.content) like lower(concat('%', :keyword, '%'))
	    """)
    Page<News> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Query("""
	    select n
	    from News n
	    where n.status = :status
	      and (
		   lower(n.title) like lower(concat('%', :keyword, '%'))
		or lower(n.summary) like lower(concat('%', :keyword, '%'))
		or lower(n.content) like lower(concat('%', :keyword, '%'))
	      )
	    """)
    Page<News> searchByKeywordAndStatus(
	    @Param("keyword") String keyword,
	    @Param("status") String status,
	    Pageable pageable
    );
}

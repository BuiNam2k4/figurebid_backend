package vn.kurisu.backend.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.kurisu.backend.dto.NewsRequest;
import vn.kurisu.backend.dto.NewsResponse;

public interface NewsService {

    NewsResponse createNews(NewsRequest request, String actorIdentifier);

    NewsResponse getNewsById(Long id);

    NewsResponse getNewsBySlug(String slug);

    NewsResponse updateNews(Long id, NewsRequest request, String actorIdentifier);

    void deleteNews(Long id, String actorIdentifier);

    Page<NewsResponse> listNews(Pageable pageable, String status, String keyword);
}

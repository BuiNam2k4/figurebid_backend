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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.kurisu.backend.dto.ApiResponse;
import vn.kurisu.backend.dto.NewsRequest;
import vn.kurisu.backend.dto.NewsResponse;
import vn.kurisu.backend.entity.User;
import vn.kurisu.backend.exception.UnauthorizedException;
import vn.kurisu.backend.service.NewsService;

@RestController
@RequestMapping("/api/v1/news")
@RequiredArgsConstructor
public class NewsController {

    private final NewsService newsService;

    @PostMapping
    public ResponseEntity<ApiResponse<NewsResponse>> createNews(
            @Valid @RequestBody NewsRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        NewsResponse response = newsService.createNews(request, requireAuthenticatedIdentifier(currentUser));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "News created successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NewsResponse>> getNewsById(@PathVariable Long id) {
        NewsResponse response = newsService.getNewsById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "News fetched successfully"));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiResponse<NewsResponse>> getNewsBySlug(@PathVariable String slug) {
        NewsResponse response = newsService.getNewsBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(response, "News fetched successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<NewsResponse>>> listNews(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        Page<NewsResponse> response = newsService.listNews(pageable, status, keyword);
        return ResponseEntity.ok(ApiResponse.success(response, "News list fetched successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<NewsResponse>> updateNews(
            @PathVariable Long id,
            @Valid @RequestBody NewsRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        NewsResponse response = newsService.updateNews(id, request, requireAuthenticatedIdentifier(currentUser));
        return ResponseEntity.ok(ApiResponse.success(response, "News updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteNews(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser
    ) {
        newsService.deleteNews(id, requireAuthenticatedIdentifier(currentUser));
        return ResponseEntity.ok(ApiResponse.success("News deleted successfully"));
    }

    private String requireAuthenticatedIdentifier(User currentUser) {
        if (currentUser == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return currentUser.getUsername();
    }
}

package vn.kurisu.backend.service;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.kurisu.backend.dto.NewsRequest;
import vn.kurisu.backend.dto.NewsResponse;
import vn.kurisu.backend.entity.News;
import vn.kurisu.backend.entity.User;
import vn.kurisu.backend.exception.ResourceNotFoundException;
import vn.kurisu.backend.exception.UnauthorizedException;
import vn.kurisu.backend.mapper.NewsMapper;
import vn.kurisu.backend.repository.NewsRepository;
import vn.kurisu.backend.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class NewsServiceImpl implements NewsService {

    private static final String DEFAULT_STATUS = "DRAFT";

    private final NewsRepository newsRepository;
    private final UserRepository userRepository;
    private final NewsMapper newsMapper;

    @Override
    public NewsResponse createNews(NewsRequest request, String actorIdentifier) {
        User actor = getUserByIdentifier(actorIdentifier);

        News news = newsMapper.toEntity(request, actor);
        news.setStatus(normalizeStatus(request.getStatus()));
        news.setSlug(resolveSlug(request.getSlug(), request.getTitle(), null));

        News savedNews = newsRepository.save(news);
        log.debug("Created news id={} by user={}", savedNews.getId(), actorIdentifier);

        return newsMapper.toResponse(savedNews);
    }

    @Override
    @Transactional(readOnly = true)
    public NewsResponse getNewsById(Long id) {
        News news = getNewsEntityById(id);
        return newsMapper.toResponse(news);
    }

    @Override
    @Transactional(readOnly = true)
    public NewsResponse getNewsBySlug(String slug) {
        News news = getNewsEntityBySlug(slug);
        return newsMapper.toResponse(news);
    }

    @Override
    public NewsResponse updateNews(Long id, NewsRequest request, String actorIdentifier) {
        User actor = getUserByIdentifier(actorIdentifier);
        News news = getNewsEntityById(id);

        validateOwnershipOrAdmin(actor, news);

        newsMapper.updateEntity(request, news);
        news.setStatus(normalizeStatus(request.getStatus()));
        news.setSlug(resolveSlug(request.getSlug(), request.getTitle(), id));

        News updatedNews = newsRepository.save(news);
        log.debug("Updated news id={} by user={}", id, actorIdentifier);

        return newsMapper.toResponse(updatedNews);
    }

    @Override
    public void deleteNews(Long id, String actorIdentifier) {
        User actor = getUserByIdentifier(actorIdentifier);
        News news = getNewsEntityById(id);

        validateOwnershipOrAdmin(actor, news);

        newsRepository.delete(news);
        log.debug("Deleted news id={} by user={}", id, actorIdentifier);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NewsResponse> listNews(Pageable pageable, String status, String keyword) {
        String normalizedStatus = normalizeOptionalStatus(status);
        String trimmedKeyword = normalizeOptionalKeyword(keyword);

        Page<News> result;

        if (trimmedKeyword != null && normalizedStatus != null) {
            result = newsRepository.searchByKeywordAndStatus(trimmedKeyword, normalizedStatus, pageable);
        } else if (trimmedKeyword != null) {
            result = newsRepository.searchByKeyword(trimmedKeyword, pageable);
        } else if (normalizedStatus != null) {
            result = newsRepository.findByStatus(normalizedStatus, pageable);
        } else {
            result = newsRepository.findAll(pageable);
        }

        return result.map(newsMapper::toResponse);
    }

    private User getUserByIdentifier(String identifier) {
        return userRepository.findByUsernameOrEmail(identifier, identifier)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found"));
    }

    private News getNewsEntityById(Long id) {
        return newsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("News not found with id: " + id));
    }

    private News getNewsEntityBySlug(String slug) {
        String normalized = slug == null ? "" : slug.trim().toLowerCase(Locale.ROOT);
        if (normalized.isBlank()) {
            throw new ResourceNotFoundException("News not found with slug: " + slug);
        }

        return newsRepository.findBySlug(normalized)
                .orElseThrow(() -> new ResourceNotFoundException("News not found with slug: " + slug));
    }

    private void validateOwnershipOrAdmin(User actor, News news) {
        boolean isOwner = news.getAuthor().getId().equals(actor.getId());
        boolean isAdmin = actor.hasRole("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException("You are not allowed to modify this news post");
        }
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return DEFAULT_STATUS;
        }
        return status.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeOptionalStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        return normalizeStatus(status);
    }

    private String normalizeOptionalKeyword(String keyword) {
        if (keyword == null) {
            return null;
        }

        String trimmed = keyword.trim();
        return trimmed.isBlank() ? null : trimmed;
    }

    private String resolveSlug(String requestedSlug, String title, Long currentId) {
        String baseSlug = slugify(requestedSlug);
        if (baseSlug.isBlank()) {
            baseSlug = slugify(title);
        }
        if (baseSlug.isBlank()) {
            baseSlug = "news";
        }

        String candidate = baseSlug;
        int suffix = 1;

        while (true) {
            Optional<News> existing = newsRepository.findBySlug(candidate);
            if (existing.isEmpty() || (currentId != null && existing.get().getId().equals(currentId))) {
                return candidate;
            }
            candidate = baseSlug + "-" + suffix++;
        }
    }

    private String slugify(String value) {
        if (value == null) {
            return "";
        }

        String normalized = Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT);

        normalized = normalized.replaceAll("[^a-z0-9]+", "-");
        normalized = normalized.replaceAll("(^-+|-+$)", "");
        return normalized;
    }
}

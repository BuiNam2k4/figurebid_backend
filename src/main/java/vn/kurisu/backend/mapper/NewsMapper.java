package vn.kurisu.backend.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import vn.kurisu.backend.dto.NewsRequest;
import vn.kurisu.backend.dto.NewsResponse;
import vn.kurisu.backend.entity.News;
import vn.kurisu.backend.entity.User;

@Mapper(componentModel = "spring")
public interface NewsMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "author", source = "author")
    @Mapping(target = "title", source = "request.title")
    @Mapping(target = "slug", source = "request.slug")
    @Mapping(target = "summary", source = "request.summary")
    @Mapping(target = "content", source = "request.content")
    @Mapping(target = "thumbnailUrl", source = "request.thumbnailUrl")
    @Mapping(target = "status", source = "request.status")
    News toEntity(NewsRequest request, User author);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "title", source = "request.title")
    @Mapping(target = "slug", source = "request.slug")
    @Mapping(target = "summary", source = "request.summary")
    @Mapping(target = "content", source = "request.content")
    @Mapping(target = "thumbnailUrl", source = "request.thumbnailUrl")
    @Mapping(target = "status", source = "request.status")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(NewsRequest request, @MappingTarget News entity);

    @Mapping(target = "authorId", source = "author.id")
    @Mapping(target = "authorUsername", source = "author.username")
    @Mapping(target = "authorEmail", source = "author.email")
    NewsResponse toResponse(News news);
}

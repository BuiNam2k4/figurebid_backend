package vn.kurisu.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewsRequest {

    @NotBlank
    @Size(max = 255)
    private String title;

    @Size(max = 255)
    private String slug;

    @Size(max = 5000)
    private String summary;

    @Size(max = 20000)
    private String content;

    @Size(max = 2000)
    private String thumbnailUrl;

    @NotBlank
    @Size(max = 30)
    private String status;
}

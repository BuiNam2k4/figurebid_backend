package vn.kurisu.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadResponse {

    private String url;
    private String publicId;
    private String format;
    private long width;
    private long height;
    private long bytes;
}

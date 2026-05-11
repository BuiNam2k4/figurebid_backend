package vn.kurisu.backend.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vn.kurisu.backend.dto.UploadResponse;
import vn.kurisu.backend.exception.BusinessLogicException;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp", "image/svg+xml"
    );

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

    /**
     * Upload a single image to Cloudinary.
     *
     * @param file   the multipart file to upload
     * @param folder optional Cloudinary folder (e.g. "products", "avatars")
     * @return UploadResponse with the resulting URL and metadata
     */
    @SuppressWarnings("unchecked")
    public UploadResponse uploadImage(MultipartFile file, String folder) {
        validateFile(file);

        try {
            Map<String, Object> options = ObjectUtils.asMap(
                    "folder", folder != null ? folder : "figure-auction",
                    "resource_type", "image",
                    "overwrite", true
            );

            Map<String, Object> result = cloudinary.uploader().upload(file.getBytes(), options);

            return UploadResponse.builder()
                    .url((String) result.get("secure_url"))
                    .publicId((String) result.get("public_id"))
                    .format((String) result.get("format"))
                    .width(toLong(result.get("width")))
                    .height(toLong(result.get("height")))
                    .bytes(toLong(result.get("bytes")))
                    .build();
        } catch (IOException e) {
            log.error("Failed to upload image to Cloudinary", e);
            throw new BusinessLogicException("Image upload failed: " + e.getMessage());
        }
    }

    /**
     * Delete an image from Cloudinary by its public ID.
     *
     * @param publicId the Cloudinary public ID of the image
     */
    @SuppressWarnings("unchecked")
    public void deleteImage(String publicId) {
        try {
            Map<String, Object> result = cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            log.info("Cloudinary delete result for [{}]: {}", publicId, result.get("result"));
        } catch (IOException e) {
            log.error("Failed to delete image from Cloudinary: {}", publicId, e);
            throw new BusinessLogicException("Image deletion failed: " + e.getMessage());
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessLogicException("File must not be empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessLogicException("File size exceeds maximum limit of 10MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BusinessLogicException(
                    "Invalid file type. Allowed types: JPEG, PNG, GIF, WebP, SVG"
            );
        }
    }

    private long toLong(Object value) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return 0L;
    }
}

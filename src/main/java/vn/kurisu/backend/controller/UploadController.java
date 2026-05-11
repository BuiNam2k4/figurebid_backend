package vn.kurisu.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import vn.kurisu.backend.dto.ApiResponse;
import vn.kurisu.backend.dto.UploadResponse;
import vn.kurisu.backend.service.CloudinaryService;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/uploads")
@RequiredArgsConstructor
public class UploadController {

    private final CloudinaryService cloudinaryService;

    /**
     * Upload a single image.
     * POST /api/v1/uploads/image
     * Content-Type: multipart/form-data
     *
     * @param file   the image file
     * @param folder optional target folder in Cloudinary (default: "figure-auction")
     */
    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UploadResponse>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", required = false) String folder
    ) {
        UploadResponse response = cloudinaryService.uploadImage(file, folder);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Image uploaded successfully"));
    }

    /**
     * Upload multiple images at once.
     * POST /api/v1/uploads/images
     * Content-Type: multipart/form-data
     *
     * @param files  the image files (max 5)
     * @param folder optional target folder in Cloudinary
     */
    @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<List<UploadResponse>>> uploadMultipleImages(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(value = "folder", required = false) String folder
    ) {
        if (files.size() > 5) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.<List<UploadResponse>>builder()
                            .status("error")
                            .message("Maximum 5 images allowed per request")
                            .build());
        }

        List<UploadResponse> responses = new ArrayList<>();
        for (MultipartFile file : files) {
            responses.add(cloudinaryService.uploadImage(file, folder));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(responses, files.size() + " image(s) uploaded successfully"));
    }

    /**
     * Delete an image by its Cloudinary public ID.
     * DELETE /api/v1/uploads/image?publicId=xxx
     *
     * @param publicId the Cloudinary public ID
     */
    @DeleteMapping("/image")
    public ResponseEntity<ApiResponse<Void>> deleteImage(
            @RequestParam("publicId") String publicId
    ) {
        cloudinaryService.deleteImage(publicId);
        return ResponseEntity.ok(ApiResponse.success("Image deleted successfully"));
    }
}

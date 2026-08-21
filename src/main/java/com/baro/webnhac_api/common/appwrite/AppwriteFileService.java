package com.baro.webnhac_api.common.appwrite;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class AppwriteFileService {

    @Value("${app.appwrite.endpoint}")
    private String endpoint;

    @Value("${app.appwrite.project-id}")
    private String projectId;

    @Value("${app.appwrite.api-key}")
    private String apiKey;

    @Value("${app.appwrite.bucket-id}")
    private String bucketId;

    private final RestTemplate restTemplate = new RestTemplate();

    public record UploadResult(String fileId, String fileUrl) {}

    /**
     * Upload file lên Appwrite
     */
    public UploadResult uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File không được để trống");
        }

        String url = String.format("%s/storage/buckets/%s/files", endpoint, bucketId);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.set("X-Appwrite-Project", projectId);
            headers.set("X-Appwrite-Key", apiKey);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

            String generatedFileId = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 20);
            body.add("fileId", generatedFileId);

            ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };
            body.add("file", resource);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            log.info("Uploading file to Appwrite. Bucket: {}, File: {}, Size: {} bytes",
                    bucketId, file.getOriginalFilename(), file.getSize());

            // Dùng Map để tránh lỗi mapping $id
            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.POST, requestEntity, Map.class);

            if (response.getStatusCode() == HttpStatus.CREATED && response.getBody() != null) {
                Map<String, Object> respBody = response.getBody();
                String fileId = (String) respBody.get("$id");

                if (fileId == null) {
                    throw new RuntimeException("Không lấy được fileId từ Appwrite response");
                }

                String fileUrl = String.format("%s/storage/buckets/%s/files/%s/view?project=%s",
                        endpoint, bucketId, fileId, projectId);

                log.info("✅ Upload success. File ID: {}", fileId);
                return new UploadResult(fileId, fileUrl);
            } else {
                throw new RuntimeException("Upload thất bại, status: " + response.getStatusCode());
            }

        } catch (HttpClientErrorException e) {
            log.error("Appwrite HTTP Error: {} - Body: {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Lỗi Appwrite: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
        } catch (IOException e) {
            log.error("Lỗi đọc file", e);
            throw new RuntimeException("Lỗi đọc dữ liệu file: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error when uploading to Appwrite", e);
            throw new RuntimeException("Lỗi kết nối Appwrite: " + e.getMessage());
        }
    }

    /**
     * Xóa file trên Appwrite
     */
    public void deleteFile(String fileId) {
        if (fileId == null || fileId.trim().isEmpty()) {
            return;
        }

        String url = String.format("%s/storage/buckets/%s/files/%s", endpoint, bucketId, fileId);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Appwrite-Project", projectId);
            headers.set("X-Appwrite-Key", apiKey);

            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

            restTemplate.exchange(url, HttpMethod.DELETE, requestEntity, Void.class);
            log.info("Deleted file from Appwrite: {}", fileId);

        } catch (Exception e) {
            log.warn("Failed to delete file {}: {}", fileId, e.getMessage());
        }
    }
}
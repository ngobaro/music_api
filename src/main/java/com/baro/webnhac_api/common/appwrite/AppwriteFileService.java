package com.baro.webnhac_api.common.appwrite;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Backend KHÔNG nhận file upload trực tiếp.
 * FE dùng Appwrite SDK upload file thẳng lên Appwrite Storage,
 * sau đó gửi file_id về Backend. Service này chỉ dùng để:
 *  - build url xem/tải file công khai
 *  - xóa file trên Appwrite khi nhạc sĩ xóa bài hát / admin từ chối vĩnh viễn
 */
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

    /**
     * Build url public để FE phát nhạc / hiển thị ảnh trực tiếp từ Appwrite.
     */
    public String getFileViewUrl(String fileId) {
        return String.format("%s/storage/buckets/%s/files/%s/view?project=%s",
                endpoint, bucketId, fileId, projectId);
    }

    /**
     * Xóa file trên Appwrite Storage (gọi khi xóa bài hát/album).
     */
    public void deleteFile(String fileId) {
        String url = String.format("%s/storage/buckets/%s/files/%s",
                endpoint, bucketId, fileId);

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Appwrite-Project", projectId);
        headers.set("X-Appwrite-Key", apiKey);

        HttpEntity<Void> request = new HttpEntity<>(headers);
        restTemplate.exchange(url, HttpMethod.DELETE, request, Void.class);
    }
}
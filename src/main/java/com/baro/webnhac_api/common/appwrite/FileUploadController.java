package com.baro.webnhac_api.common.appwrite;

import com.baro.webnhac_api.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileUploadController {

    private final AppwriteFileService appwriteFileService;

    /**
     * FE gửi file (mp3 hoặc ảnh cover) dạng multipart/form-data, field name = "file".
     * BE upload hộ lên Appwrite rồi trả về fileId + fileUrl để FE dùng khi gọi POST /songs.
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('NHAC_SI', 'ADMIN', 'STAFF')")
    public ApiResponse<UploadFileResponse> upload(@RequestParam("file") MultipartFile file) {
        AppwriteFileService.UploadResult result = appwriteFileService.uploadFile(file);
        return ApiResponse.success(
                "Upload thành công",
                new UploadFileResponse(result.fileId(), result.fileUrl())
        );
    }
}
package com.baro.webnhac_api.common.appwrite;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UploadFileResponse {
    private String fileId;
    private String fileUrl;
}
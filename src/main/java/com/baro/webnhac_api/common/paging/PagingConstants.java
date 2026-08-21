package com.baro.webnhac_api.common.paging;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PagingConstants {

    public static final String DEFAULT_PAGE = "1";
    public static final String DEFAULT_LIMIT = "20";
    public static final int MAX_LIMIT = 100;

    private PagingConstants() {
    }

    /**
     * Chuyển page (1-indexed, từ client) + limit thành Pageable, có clamp để
     * chống client truyền page/limit âm hoặc limit quá lớn gây quá tải DB.
     */
    public static Pageable of(int page, int limit) {
        int safePage = Math.max(page - 1, 0);
        int safeLimit = Math.min(Math.max(limit, 1), MAX_LIMIT);
        return PageRequest.of(safePage, safeLimit);
    }

    public static Pageable of(int page, int limit, Sort sort) {
        int safePage = Math.max(page - 1, 0);
        int safeLimit = Math.min(Math.max(limit, 1), MAX_LIMIT);
        return PageRequest.of(safePage, safeLimit, sort);
    }
}

package com.baro.webnhac_api.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    // ===== Auth =====
    EMAIL_OR_PHONE_REQUIRED(400, "Cần nhập email hoặc số điện thoại", HttpStatus.BAD_REQUEST),
    EMAIL_ALREADY_EXISTS(400, "Email đã được sử dụng", HttpStatus.BAD_REQUEST),
    PHONE_ALREADY_EXISTS(400, "Số điện thoại đã được sử dụng", HttpStatus.BAD_REQUEST),
    INVALID_CREDENTIALS(401, "Sai thông tin đăng nhập", HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID(401, "Token không hợp lệ hoặc đã hết hạn", HttpStatus.UNAUTHORIZED),
    OTP_INVALID(400, "Mã OTP không đúng hoặc đã hết hạn", HttpStatus.BAD_REQUEST),
    WRONG_OLD_PASSWORD(400, "Mật khẩu hiện tại không đúng", HttpStatus.BAD_REQUEST),

    // ===== Authorization =====
    ACCESS_DENIED(403, "Bạn không có quyền thực hiện hành động này", HttpStatus.FORBIDDEN),
    ACCOUNT_LOCKED(403, "Tài khoản đã bị khóa", HttpStatus.FORBIDDEN),

    // ===== User =====
    USER_NOT_FOUND(404, "Không tìm thấy người dùng", HttpStatus.NOT_FOUND),

    // ===== Song / Album =====
    SONG_NOT_FOUND(404, "Không tìm thấy bài hát", HttpStatus.NOT_FOUND),
    ALBUM_NOT_FOUND(404, "Không tìm thấy album", HttpStatus.NOT_FOUND),
    SONG_NOT_APPROVED(400, "Bài hát chưa được duyệt", HttpStatus.BAD_REQUEST),
    NOT_OWNER_OF_RESOURCE(403, "Bạn không phải chủ sở hữu nội dung này", HttpStatus.FORBIDDEN),

    // ===== Thể loại =====
    THE_LOAI_NOT_FOUND(404, "Không tìm thấy thể loại", HttpStatus.NOT_FOUND),
    THE_LOAI_ALREADY_EXISTS(400, "Thể loại đã tồn tại", HttpStatus.BAD_REQUEST),

    // ===== Yêu cầu trở thành nhạc sĩ =====
    ARTIST_REQUEST_NOT_FOUND(404, "Không tìm thấy yêu cầu", HttpStatus.NOT_FOUND),
    ARTIST_REQUEST_ALREADY_PENDING(400, "Bạn đã có 1 yêu cầu đang chờ duyệt", HttpStatus.BAD_REQUEST),
    ALREADY_ARTIST(400, "Bạn đã là nhạc sĩ rồi", HttpStatus.BAD_REQUEST),

    // ===== Playlist =====
    PLAYLIST_NOT_FOUND(404, "Không tìm thấy playlist", HttpStatus.NOT_FOUND),
    SONG_ALREADY_IN_PLAYLIST(400, "Bài hát đã có trong playlist", HttpStatus.BAD_REQUEST),
    SONG_NOT_IN_PLAYLIST(404, "Bài hát không có trong playlist", HttpStatus.NOT_FOUND),
    UPLOAD_FAILED(500, "Tải file lên thất bại, vui lòng thử lại", HttpStatus.INTERNAL_SERVER_ERROR),

    // ===== Bình luận / Báo cáo vi phạm =====
    COMMENT_NOT_FOUND(404, "Không tìm thấy bình luận", HttpStatus.NOT_FOUND),
    PARENT_COMMENT_NOT_FOUND(404, "Không tìm thấy bình luận cha", HttpStatus.NOT_FOUND),
    REPORT_NOT_FOUND(404, "Không tìm thấy báo cáo", HttpStatus.NOT_FOUND),
    INVALID_REPORT_TARGET(400, "Loại đối tượng báo cáo không hợp lệ", HttpStatus.BAD_REQUEST),

    // ===== Payment =====
    PLAN_NOT_FOUND(404, "Không tìm thấy gói thành viên", HttpStatus.NOT_FOUND),
    PAYMENT_NOT_FOUND(404, "Không tìm thấy giao dịch thanh toán", HttpStatus.NOT_FOUND),
    INVALID_SIGNATURE(400, "Sai chữ ký xác thực giao dịch", HttpStatus.BAD_REQUEST),

    // ===== Generic =====
    VALIDATION_ERROR(400, "Dữ liệu không hợp lệ", HttpStatus.BAD_REQUEST),
    INTERNAL_SERVER_ERROR(500, "Lỗi hệ thống, vui lòng thử lại sau", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;
}
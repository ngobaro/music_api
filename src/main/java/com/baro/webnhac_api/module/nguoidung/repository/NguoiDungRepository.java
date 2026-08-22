package com.baro.webnhac_api.module.nguoidung.repository;

import com.baro.webnhac_api.enums.Role;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NguoiDungRepository extends JpaRepository<NguoiDung, Long> {

    /**
     * Danh sách Staff/Admin đang hoạt động - dùng để phát thông báo nội dung mới cần duyệt.
     */
    @Query("""
            SELECT n FROM NguoiDung n
            WHERE n.vaiTro IN (com.baro.webnhac_api.enums.Role.STAFF, com.baro.webnhac_api.enums.Role.ADMIN)
              AND n.laHoatDong = true
            """)
    List<NguoiDung> findActiveStaffAndAdmins();

    Optional<NguoiDung> findByEmail(String email);

    Optional<NguoiDung> findBySoDienThoai(String soDienThoai);

    boolean existsByEmail(String email);

    boolean existsBySoDienThoai(String soDienThoai);

    /**
     * Login bằng email HOẶC số điện thoại đều dùng được 1 ô input,
     * FE chỉ cần gửi lên field "tenDangNhap"
     */
    Optional<NguoiDung> findByEmailOrSoDienThoai(String email, String soDienThoai);

    /**
     * Tìm kiếm + filter cho trang Admin quản lý user.
     * search: tìm theo họ tên hoặc email (không phân biệt hoa thường), truyền null/"" nếu không search.
     * vaiTro: lọc theo vai trò, truyền null nếu lấy tất cả.
     */
    @Query("""
            SELECT u FROM NguoiDung u
            WHERE (:search IS NULL OR :search = ''
                   OR LOWER(u.hoTen) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:vaiTro IS NULL OR u.vaiTro = :vaiTro)
            """)
    Page<NguoiDung> searchUsers(@Param("search") String search, @Param("vaiTro") Role vaiTro, Pageable pageable);

    /**
     * Danh sách nghệ sĩ mới nhất (mới trở thành nhạc sĩ gần đây) - dùng cho sidebar "Ca sĩ".
     */
    @Query("""
            SELECT n FROM NguoiDung n
            WHERE n.vaiTro = com.baro.webnhac_api.enums.Role.NHAC_SI
              AND n.laHoatDong = true
            ORDER BY n.createdAt DESC
            """)
    Page<NguoiDung> findRecentArtists(Pageable pageable);

    /**
     * Danh sách nghệ sĩ nổi tiếng nhất, xếp theo tổng lượt nghe các bài hát đã duyệt.
     */
    @Query("""
            SELECT n FROM NguoiDung n
            LEFT JOIN BaiHat b ON b.nhacSi.id = n.id AND b.trangThai = com.baro.webnhac_api.enums.TrangThaiDuyet.DA_DUYET
            WHERE n.vaiTro = com.baro.webnhac_api.enums.Role.NHAC_SI
              AND n.laHoatDong = true
            GROUP BY n.id
            ORDER BY COALESCE(SUM(b.luotNghe), 0) DESC
            """)
    Page<NguoiDung> findPopularArtists(Pageable pageable);

    /**
     * Tìm nghệ sĩ theo tên - dùng cho thanh tìm kiếm chung.
     */
    @Query("""
            SELECT n FROM NguoiDung n
            WHERE n.vaiTro = com.baro.webnhac_api.enums.Role.NHAC_SI
              AND n.laHoatDong = true
              AND LOWER(n.hoTen) LIKE LOWER(CONCAT('%', :search, '%'))
            ORDER BY n.hoTen ASC
            """)
    Page<NguoiDung> searchArtists(@Param("search") String search, Pageable pageable);
}

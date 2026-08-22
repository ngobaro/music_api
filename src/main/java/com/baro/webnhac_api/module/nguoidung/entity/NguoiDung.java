package com.baro.webnhac_api.module.nguoidung.entity;

import com.baro.webnhac_api.common.entity.AuditableEntity;
import com.baro.webnhac_api.enums.GoiThanhVien;
import com.baro.webnhac_api.enums.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "nguoi_dung")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class NguoiDung extends AuditableEntity implements UserDetails {

    @Column(name = "ho_ten", nullable = false, length = 100)
    private String hoTen;

    @Column(name = "email", unique = true, length = 150)
    private String email;

    @Column(name = "so_dien_thoai", unique = true, length = 15)
    private String soDienThoai;

    @Column(name = "mat_khau_hash")
    private String matKhauHash;

    @Column(name = "anh_dai_dien", length = 500)
    private String anhDaiDien;

    @Column(name = "tieu_su", columnDefinition = "TEXT")
    private String tieuSu;

    @Enumerated(EnumType.STRING)
    @Column(name = "vai_tro", nullable = false)
    @Builder.Default
    private Role vaiTro = Role.USER;

    @Enumerated(EnumType.STRING)
    @Column(name = "goi_thanh_vien", nullable = false)
    @Builder.Default
    private GoiThanhVien goiThanhVien = GoiThanhVien.FREE;

    @Column(name = "ngay_het_han_goi")
    private LocalDateTime ngayHetHanGoi;

    @Column(name = "la_hoat_dong", nullable = false)
    @Builder.Default
    private Boolean laHoatDong = true;

    @Column(name = "da_xac_thuc", nullable = false)
    @Builder.Default
    private Boolean daXacThuc = false;

    // ===== UserDetails (Spring Security dùng entity này luôn làm Principal) =====

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + vaiTro.name()));
    }

    @Override
    public String getPassword() {
        return matKhauHash;
    }

    @Override
    public String getUsername() {
        return email != null ? email : soDienThoai;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return laHoatDong;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return laHoatDong;
    }
}
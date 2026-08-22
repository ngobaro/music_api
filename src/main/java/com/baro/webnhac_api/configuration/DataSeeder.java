package com.baro.webnhac_api.configuration;

import com.baro.webnhac_api.enums.Role;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.nguoidung.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Tự động tạo 1 tài khoản ADMIN mặc định khi khởi động lần đầu (nếu chưa có ai có role ADMIN).
 * Tránh phải vào DB sửa tay vai_tro mỗi lần setup môi trường mới.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataSeeder {

    private final PasswordEncoder passwordEncoder;

    @Bean
    ApplicationRunner seedAdminUser(NguoiDungRepository nguoiDungRepository) {
        return args -> {
            boolean adminExists = nguoiDungRepository.findByEmail("admin@webnhac.com").isPresent();

            if (!adminExists) {
                NguoiDung admin = NguoiDung.builder()
                        .hoTen("Administrator")
                        .email("admin@webnhac.com")
                        .matKhauHash(passwordEncoder.encode("Admin@123"))
                        .vaiTro(Role.ADMIN)
                        .laHoatDong(true)
                        .daXacThuc(true)
                        .build();

                nguoiDungRepository.save(admin);

                log.warn("==============================================");
                log.warn("Đã tạo tài khoản ADMIN mặc định:");
                    log.warn("  email: admin@webnhac.com");
                log.warn("  password: Admin@123");
                log.warn("  → Vui lòng đổi mật khẩu ngay sau khi đăng nhập lần đầu!");
                log.warn("==============================================");
            }
        };
    }
}
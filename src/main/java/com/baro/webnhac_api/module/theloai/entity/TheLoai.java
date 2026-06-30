package com.baro.webnhac_api.module.theloai.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "the_loai")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TheLoai {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_the_loai", nullable = false, unique = true, length = 100)
    private String tenTheLoai;

    @Column(name = "anh_dai_dien", length = 500)
    private String anhDaiDien;
}
package com.baro.webnhac_api.module.thongbao.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WebSocketEvent {
    private String event;   // VD: "song_approved", "new_comment", "wallet_updated"
    private Object payload; // data đi kèm
}
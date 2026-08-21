package com.baro.webnhac_api.module.payment.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VnpayReturnRequest {
    private String vnp_TxnRef;
    private String vnp_ResponseCode;
    private String vnp_TransactionNo;
    private String vnp_Amount;
    private String vnp_OrderInfo;
    private String vnp_PayDate;
    private String vnp_SecureHash;
}
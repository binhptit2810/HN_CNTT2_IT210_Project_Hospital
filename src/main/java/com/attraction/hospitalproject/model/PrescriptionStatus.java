package com.attraction.hospitalproject.model;

public enum PrescriptionStatus {
    CHO_PHAT,  // Chờ cấp phát (kho không có hoặc chưa được admin cấp)
    DA_PHAT,   // Đã cấp phát (kho đã cấp lần này)
    TU_CHOI    // Từ chối cấp phát
}

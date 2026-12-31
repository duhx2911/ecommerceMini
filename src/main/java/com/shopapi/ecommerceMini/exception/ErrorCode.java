package com.shopapi.ecommerceMini.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    // 400
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Dữ liệu không hợp lệ"),
    MALFORMED_REQUEST(HttpStatus.BAD_REQUEST, "Request không đúng định dạng"),
    PAYMENT_METHOD_INVALID(HttpStatus.BAD_REQUEST, "Phương thức thanh toán không hợp lệ"),
    PAYMENT_AMOUNT_EXCEEDED(HttpStatus.BAD_REQUEST, "Số tiền vượt hạn mức"),
    INVALID_SORT_FIELD(HttpStatus.BAD_REQUEST, "Trường sắp xếp không hợp lệ"),


    // 404
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy tài nguyên"),

    // 409
    CATEGORY_NAME_DUPLICATED(HttpStatus.CONFLICT, "Tên category đã tồn tại"),
    CATEGORY_HAS_PRODUCTS(HttpStatus.CONFLICT, "Category đang có sản phẩm"),
    DATA_CONFLICT(HttpStatus.CONFLICT, "Dữ liệu bị xung đột"),
    PRODUCT_NOT_AVAILABLE(HttpStatus.CONFLICT, "Sản phẩm đang ngừng bán"),
    INSUFFICIENT_STOCK(HttpStatus.CONFLICT, "Không đủ hàng trong kho"),

    // 500
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Đã có lỗi xảy ra, vui lòng thử lại sau");

    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus getStatus() { return status; }
    public String getDefaultMessage() { return defaultMessage; }
}


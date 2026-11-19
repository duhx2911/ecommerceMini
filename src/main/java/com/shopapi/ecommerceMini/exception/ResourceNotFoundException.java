package com.shopapi.ecommerceMini.exception;

public class ResourceNotFoundException extends AppException {

    public ResourceNotFoundException(String resourceName, Object id) {
        super(ErrorCode.RESOURCE_NOT_FOUND,
                "Không tìm thấy " + resourceName + " với id " + id);
    }
}


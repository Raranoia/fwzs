package com.house.common.constant;

public interface ResponseCode {

    int SUCCESS = 0;
    int FAILED = -1;

    int UNAUTHORIZED = 401;
    int FORBIDDEN = 403;
    int NOT_FOUND = 404;
    int VALIDATE_FAILED = 1001;
    int BUSINESS_ERROR = 1002;
}


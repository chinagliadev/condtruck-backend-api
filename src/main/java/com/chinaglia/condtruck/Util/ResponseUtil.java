package com.chinaglia.condtruck.Util;

import java.util.List;

import com.chinaglia.condtruck.DTO.response.ApiResponseError;

public final class ResponseUtil {

    private ResponseUtil() {
    }

    public static <T> ApiResponseError<T> error(
            List<String> errors,
            String message,
            int errorCode,
            String path
    ) {

        ApiResponseError<T> response = new ApiResponseError<>();

        response.setSuccess(false);
        response.setMessage(message);
        response.setData(null);
        response.setErrors(errors);
        response.setErrorCode(errorCode);
        response.setTimestamp(System.currentTimeMillis());
        response.setPath(path);

        return response;
    }

    public static <T> ApiResponseError<T> error(
            String error,
            String message,
            int errorCode,
            String path
    ) {
        return error(List.of(error), message, errorCode, path);
    }
}

package com.example.chronicdisease;

import lombok.Data;

@Data
public class Response<T> {
    private int code;
    private String message;
    private T data;

    private Response(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Response<T> newSuccess(T data) {
        return new Response<>(200, "success", data);
    }

    public static <T> Response<T> newFail(String message) {
        return new Response<>(500, message, null);
    }

    public static <T> Response<T> newFail(int code, String message) {
        return new Response<>(code, message, null);
    }
}


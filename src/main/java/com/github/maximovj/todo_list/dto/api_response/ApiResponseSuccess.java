package com.github.maximovj.todo_list.dto.api_response;

import org.springframework.http.HttpStatus;

public class ApiResponseSuccess<T> extends ApiResponseDetailsDto<T> {

    public ApiResponseSuccess(
        HttpStatus status,
        String message,
        T data
    ) {
        super(
            status.value(),
            status.getReasonPhrase(),
            "success",
            true,
            message,
            data,
            null,
            null,
            null);
    }
    
}


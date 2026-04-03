package com.github.maximovj.todo_list.exceptions;

import java.util.List;

import com.github.maximovj.todo_list.dto.api_response.ApiErrorDto;


public class BaseCustomException extends RuntimeException {

    public final List<ApiErrorDto> errors;

    public BaseCustomException(String message) {
        super(message);
        this.errors = List.of();
    }

    public BaseCustomException(String message, List<ApiErrorDto> errors) {
        super(message);
        this.errors = errors;
    }

    public List<ApiErrorDto> getErrors() {
        return errors;
    }
    
}

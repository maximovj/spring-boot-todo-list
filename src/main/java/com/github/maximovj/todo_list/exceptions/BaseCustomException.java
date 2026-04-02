package com.github.maximovj.todo_list.exceptions;

import java.util.List;

import com.github.maximovj.todo_list.dto.api_response.ApiErrorDto;


public class BaseCustomException extends RuntimeException {

    protected final List<ApiErrorDto> errors;

    protected BaseCustomException(String message) {
        super(message);
        this.errors = List.of();
    }

    protected BaseCustomException(String message, List<ApiErrorDto> errors) {
        super(message);
        this.errors = errors;
    }

    public List<ApiErrorDto> getErrors() {
        return errors;
    }
    
}

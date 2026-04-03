package com.github.maximovj.todo_list.exceptions;

import java.util.List;

import com.github.maximovj.todo_list.dto.api_response.ApiErrorDto;

public class ResourceNotFoundException extends BaseCustomException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String message, List<ApiErrorDto> errors) {
        super(message);
    }

}
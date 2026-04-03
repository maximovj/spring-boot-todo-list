package com.github.maximovj.todo_list.exceptions;

import java.util.List;

import com.github.maximovj.todo_list.dto.api_response.ApiErrorDto;


public class NotFoundException extends BaseCustomException {

    public NotFoundException(String message) {
        super(message);
    }
    
    public NotFoundException(String message, List<ApiErrorDto> errors) {
        super(message);
    }
    
}


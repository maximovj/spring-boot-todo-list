package com.github.maximovj.todo_list.exceptions;

import java.util.List;

import com.github.maximovj.todo_list.dto.api_response.ApiErrorDto;


public class BadRequestException extends BaseCustomException {

    public BadRequestException(String message) {
        super(message);
    }
    
    public BadRequestException(String message, List<ApiErrorDto> errors) {
        super(message);
    }

}

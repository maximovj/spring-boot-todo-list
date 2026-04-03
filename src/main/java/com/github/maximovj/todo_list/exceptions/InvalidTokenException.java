package com.github.maximovj.todo_list.exceptions;

import java.util.List;


import com.github.maximovj.todo_list.dto.api_response.ApiErrorDto;

public class InvalidTokenException extends BaseCustomException {

    public InvalidTokenException(String message) {
        super(message);
    }
    
    public InvalidTokenException(String message, List<ApiErrorDto> errors) {
        super(message);
    }

}

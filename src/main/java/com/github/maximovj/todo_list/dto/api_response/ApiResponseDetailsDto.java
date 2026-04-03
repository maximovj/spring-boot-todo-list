package com.github.maximovj.todo_list.dto.api_response;


import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponseDetailsDto<T> {

    private int status_code; // 200, 201, 400, 404, etc.

    private String reason; // significa de status_code

    private String status; // success, error
    
    private Boolean success; // true, false

    private String message;

    private T content;

    private String error;

    private List<ApiErrorDto> errors;

    private Map<String, Object> metadata;

}

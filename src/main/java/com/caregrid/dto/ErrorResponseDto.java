package com.caregrid.dto;

import lombok.Data;

@Data
public class ErrorResponseDto {
    private String message;
    private int statusCode;
    private String error;

}

package com.tmdt.m4s3b4.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponseError {
    private int status;
    private String message;
    private List<String> errors;
    private LocalDateTime timestamp;
}

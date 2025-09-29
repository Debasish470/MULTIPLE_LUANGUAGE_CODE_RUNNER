package com.example.codeexecutor.model;

import lombok.Data;

@Data
public class CodeResponse {
    private boolean success;
    private String output;
    private String error;
    private long executionTimeMs;
}

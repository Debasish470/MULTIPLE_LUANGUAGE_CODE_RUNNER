package com.example.codeexecutor.model;

import lombok.Data;
import java.util.List;

@Data
public class CodeRequest {
    private String language; // java, python, javascript, typescript
    private String source;
    private List<String> testCases; // Optional
}

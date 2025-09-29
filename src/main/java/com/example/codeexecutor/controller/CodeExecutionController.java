package com.example.codeexecutor.controller;

import com.example.codeexecutor.model.CodeRequest;
import com.example.codeexecutor.model.CodeResponse;
import com.example.codeexecutor.service.CodeExecutorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CodeExecutionController {

    private final CodeExecutorService codeExecutorService;

    @PostMapping("/execute")
    public CodeResponse executeCode(@RequestBody CodeRequest request) throws Exception {
        return codeExecutorService.execute(request);
    }
}

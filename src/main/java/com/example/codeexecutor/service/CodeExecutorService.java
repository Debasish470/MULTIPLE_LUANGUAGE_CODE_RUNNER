package com.example.codeexecutor.service;

import com.example.codeexecutor.model.CodeRequest;
import com.example.codeexecutor.model.CodeResponse;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import java.util.concurrent.TimeUnit;




@Service
public class CodeExecutorService {

    public CodeResponse execute(CodeRequest req) throws IOException, InterruptedException {
        String lang = req.getLanguage().trim().toLowerCase();
        Path workDir = Paths.get("sandbox").toAbsolutePath();
        Files.createDirectories(workDir);

        String filename;
        switch (lang) {
            case "java": filename = "Main.java"; break;
            case "python": filename = "main.py"; break;
            case "javascript": filename = "main.js"; break;
            case "typescript": filename = "main.ts"; break;
            default: throw new IllegalArgumentException("Unsupported language: " + lang);
        }

        Path sourceFile = workDir.resolve(filename);
        Files.writeString(sourceFile, req.getSource());

        String cmd;
        switch (lang) {
            case "java":
                cmd = "docker-compose run --rm java-runner sh -c \"javac Main.java && java Main\"";
                break;
            case "python":
                cmd = "docker-compose run --rm python-runner python main.py";
                break;
            case "javascript":
                cmd = "docker-compose run --rm javascript-runner node main.js";
                break;
            case "typescript":
                cmd = "docker-compose run --rm typescript-runner ts-node main.ts";
                break;
            default:
                throw new IllegalArgumentException("Unsupported language: " + lang);
        }

        Process process = Runtime.getRuntime().exec(cmd);
        boolean finished = process.waitFor(5, TimeUnit.SECONDS);

        CodeResponse response = new CodeResponse();
        if (!finished) {
            process.destroy();
            response.setSuccess(false);
            response.setError("Execution timed out");
            response.setOutput("");
            return response;
        }

        String output = new String(process.getInputStream().readAllBytes());
        String error = new String(process.getErrorStream().readAllBytes());

        boolean success = !output.isEmpty() || error.isEmpty();
        response.setSuccess(success);
        //response.setSuccess(error.isEmpty());
        response.setOutput(output.trim());
        response.setError(error.trim());
        response.setExecutionTimeMs(process.info().totalCpuDuration().orElse(java.time.Duration.ofMillis(0)).toMillis());

        // Delete only the source file
        Files.deleteIfExists(sourceFile);

        return response;
    }
}




// package com.example.codeexecutor.service;

// import com.example.codeexecutor.model.CodeRequest;
// import com.example.codeexecutor.model.CodeResponse;
// import org.springframework.stereotype.Service;

// import java.io.File;
// import java.io.IOException;
// import java.nio.file.*;
// import java.util.Comparator;
// import java.util.concurrent.TimeUnit;

// @Service
// public class CodeExecutorService {

//     public CodeResponse execute(CodeRequest req) throws IOException, InterruptedException {
//         String lang = req.getLanguage().trim().toLowerCase();
//         Path workDir = Paths.get("sandbox").toAbsolutePath(); // Mounted folder

//         String filename;
//         switch (lang) {
//             case "java": filename = "Main.java"; break;
//             case "python": filename = "main.py"; break;
//             case "javascript": filename = "main.js"; break;
//             case "typescript": filename = "main.ts"; break;
//             default: throw new IllegalArgumentException("Unsupported language: " + lang);
//         }

//         Path sourceFile = workDir.resolve(filename);
//         Files.writeString(sourceFile, req.getSource());

//         String cmd;
//         switch (lang) {
//             case "java":
//                 cmd = "docker-compose run --rm java-runner sh -c 'javac Main.java && java Main'";
//                 break;
//             case "python":
//                 cmd = "docker-compose run --rm python-runner python main.py";
//                 break;
//             case "javascript":
//                 cmd = "docker-compose run --rm javascript-runner node main.js";
//                 break;
//             case "typescript":
//                 cmd = "docker-compose run --rm typescript-runner ts-node main.ts";
//                 break;
//             default:
//                 throw new IllegalArgumentException("Unsupported language: " + lang);
//         }

//         Process process = Runtime.getRuntime().exec(cmd);
//         boolean finished = process.waitFor(5, TimeUnit.SECONDS); // 5s timeout

//         CodeResponse response = new CodeResponse();
//         if (!finished) {
//             process.destroy();
//             response.setSuccess(false);
//             response.setError("Execution timed out");
//             response.setOutput("");
//             return response;
//         }

//         String output = new String(process.getInputStream().readAllBytes());
//         String error = new String(process.getErrorStream().readAllBytes());

//         response.setSuccess(error.isEmpty());
//         response.setOutput(output.trim());
//         response.setError(error.trim());
//         response.setExecutionTimeMs(process.info().totalCpuDuration().orElseThrow().toMillis());

//         // Optional cleanup
//         Files.walk(workDir).filter(Files::isRegularFile).map(Path::toFile).forEach(File::delete);

//         return response;
//     }
// }

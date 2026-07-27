package com.refresh.refresh.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class ExecutePythonService {

    @Value("${python.executable.path:python}")
    private String pythonExecutablePath;

    @Value("${python.scripts.directory:scripts_py}")
    private String scriptsDirectory;

    @Value("${python.execution.timeout:300}")
    private long executionTimeoutSeconds;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 네이버 뉴스 크롤링 실행
     * 
     * @return 크롤링 결과 JSON 문자열
     */
    public String executeNewsCrawling() {
        try {
            List<String> command = new ArrayList<>();
            command.add(pythonExecutablePath);
            command.add(getScriptPath("crawling_script/crawling_txt.py"));

            log.info("뉴스 크롤링 스크립트 실행 시작");
            String rawOutput = executeCommand(command);
            log.info("뉴스 크롤링 스크립트 실행 완료");
            
            return extractJsonFromOutput(rawOutput);

        } catch (Exception e) {
            log.error("뉴스 크롤링 실행 중 오류", e);
            return "{\"success\": false, \"hasNewArticles\": false, \"message\": \"크롤링 실행 실패\"}";
        }
    }

    /**
     * AI 키워드 추출 실행 (전체 파일)
     * 
     * @param articleDirectory 기사 디렉토리 경로
     * @return AI 키워드 추출 결과 JSON 문자열
     */
    public String executeAiKeywordExtraction(String articleDirectory) throws Exception {
        log.info("AI 키워드 추출 시작 - 디렉토리: {}", articleDirectory);
        
        String scriptPath = getScriptPath("AI_script/ai_keyword.py");
        
        List<String> command = Arrays.asList(
            pythonExecutablePath,
            scriptPath,
            articleDirectory
        );
        
        String output = executeCommand(command);
        String jsonResult = extractJsonFromOutput(output);
        
        log.info("AI 키워드 추출 완료");
        return jsonResult;
    }

    /**
     * AI 키워드 추출 실행 (범위 지정)
     * 
     * @param articleDirectory 기사 디렉토리 경로
     * @param range 처리할 파일 범위 (예: "1-10", "1,3,5", "all")
     * @return AI 키워드 추출 결과 JSON 문자열
     */
    public String executeAiKeywordExtraction(String articleDirectory, String range) throws Exception {
        log.info("AI 키워드 추출 시작 - 디렉토리: {}, 범위: {}", articleDirectory, range);
        
        String scriptPath = getScriptPath("AI_script/ai_keyword.py");
        
        List<String> command = Arrays.asList(
            pythonExecutablePath,
            scriptPath,
            articleDirectory,
            range
        );
        
        String output = executeCommand(command);
        String jsonResult = extractJsonFromOutput(output);
        
        log.info("AI 키워드 추출 완료 - 범위: {}", range);
        return jsonResult;
    }

    /**
     * AI 키워드 추출 실행 (크롤링 개수 기반 자동 범위 설정)
     * 
     * @param articleDirectory 기사 디렉토리 경로
     * @param crawlNum 크롤링된 기사 개수
     * @return AI 키워드 추출 결과 JSON 문자열
     */
    public String executeAiKeywordExtractionByCrawlNum(String articleDirectory, int crawlNum) throws Exception {
        String range;
        if (crawlNum <= 0) {
            range = "all";
        } else if (crawlNum == 1) {
            range = "1";
        } else {
            range = "1-" + crawlNum;
        }
        
        log.info("크롤링 개수 기반 AI 키워드 추출 - 개수: {}, 범위: {}", crawlNum, range);
        return executeAiKeywordExtraction(articleDirectory, range);
    }

    /**
     * 출력 결과에서 JSON 문자열 추출 (공통 헬퍼)
     */
    public String extractJsonFromOutput(String output) {
        if (output == null || output.isBlank()) {
            return "{\"success\": false, \"message\": \"출력이 비어있습니다.\"}";
        }

        String startMarker = "=== JSON_RESULT_START ===";
        String endMarker = "=== JSON_RESULT_END ===";
        
        int startIndex = output.indexOf(startMarker);
        int endIndex = output.indexOf(endMarker);
        
        if (startIndex != -1 && endIndex != -1) {
            return output.substring(startIndex + startMarker.length(), endIndex).trim();
        }
        
        String[] lines = output.split("\n");
        for (int i = lines.length - 1; i >= 0; i--) {
            String line = lines[i].trim();
            if (line.startsWith("{") && line.endsWith("}")) {
                try {
                    objectMapper.readTree(line);
                    return line;
                } catch (Exception ignored) {
                }
            }
        }
        
        return output.trim();
    }

    /**
     * 크롤링 결과 JSON에서 기사 디렉토리 경로 추출 (공통 헬퍼)
     */
    public String extractArticleDirectory(JsonNode crawlingJson) {
        if (crawlingJson == null) {
            return "../../data/crawling/naver_articles";
        }
        String directory = crawlingJson.path("articleDirectory").asText("");
        if (directory.isEmpty()) {
            directory = "../../data/crawling/naver_articles";
        }
        return directory;
    }

    /**
     * 파이썬 명령어 실행 - UTF-8 인코딩 설정
     */
    private String executeCommand(List<String> command) throws Exception {
        log.info("실행할 명령어: {}", String.join(" ", command));
        
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        
        Map<String, String> env = processBuilder.environment();
        env.put("PYTHONIOENCODING", "utf-8");
        env.put("PYTHONLEGACYWINDOWSSTDIO", "utf-8");
        env.put("HF_HUB_DISABLE_SYMLINKS_WARNING", "1");
        
        processBuilder.redirectErrorStream(true);
        
        Process process = processBuilder.start();
        
        StringBuilder output = new StringBuilder();
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                log.info("Python 출력: {}", line);
            }
        }
        
        boolean finished = process.waitFor(executionTimeoutSeconds, TimeUnit.SECONDS);
        
        if (!finished) {
            process.destroyForcibly();
            throw new RuntimeException("파이썬 스크립트 실행 시간 초과 (" + executionTimeoutSeconds + "초)");
        }
        
        int exitCode = process.exitValue();
        
        if (exitCode != 0) {
            log.error("파이썬 스크립트 실행 실패 (Exit Code: {})", exitCode);
            throw new RuntimeException("파이썬 스크립트 실행 실패 (Exit Code: " + exitCode + ")");
        }
        
        return output.toString().trim();
    }

    /**
     * 스크립트 파일 경로 생성
     */
    private String getScriptPath(String scriptName) throws IOException {
        Path scriptPath = Paths.get(scriptsDirectory, scriptName);
        log.info("스크립트 경로: {}", scriptPath.toAbsolutePath());
        
        if (!Files.exists(scriptPath)) {
            log.error("파이썬 스크립트를 찾을 수 없습니다: {}", scriptPath.toAbsolutePath());
            throw new IOException("파이썬 스크립트를 찾을 수 없습니다: " + scriptPath.toAbsolutePath());
        }
        
        return scriptPath.toAbsolutePath().toString();
    }
}

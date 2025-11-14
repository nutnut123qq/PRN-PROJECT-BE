package com.se.hub.application.projectmanagementservice.codegrader.utils;

import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.codegrader.constant.CodeGraderConstants;
import com.se.hub.application.projectmanagementservice.codegrader.constant.CodeGraderMessages;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class GitUtils {
    
    @Value("${github.api.token:}")
    private String githubToken;
    
    @Value("${github.username:}")
    private String githubUsername;
    
    public String cloneRepositoryWithFallback(String repositoryUrl, String username, String password) throws GitAPIException, IOException {
        Path repoPath = Paths.get(CodeGraderConstants.REPO_FOLDER);
        if (!Files.exists(repoPath)) {
            Files.createDirectories(repoPath);
        }
        
        String repoName = extractRepoName(repositoryUrl);
        Path targetPath = repoPath.resolve(repoName + "_" + System.currentTimeMillis());
        
        var cloneCommand = Git.cloneRepository()
                .setURI(repositoryUrl)
                .setDirectory(targetPath.toFile())
                .setTimeout(60);
        
        // Use GitHub token if available
        if (githubToken != null && !githubToken.isBlank()) {
            cloneCommand.setCredentialsProvider(
                new UsernamePasswordCredentialsProvider(githubToken, ""));
        } else if (username != null && password != null && !username.isBlank() && !password.isBlank()) {
            cloneCommand.setCredentialsProvider(
                new UsernamePasswordCredentialsProvider(username, password));
        }
        
        cloneCommand.call().close();
        
        return targetPath.toString();
    }
    
    public void cleanupRepository(String repositoryPath) {
        if (repositoryPath == null || repositoryPath.trim().isEmpty()) {
            return;
        }
        
        Path path = Paths.get(repositoryPath);
        if (!Files.exists(path)) {
            return;
        }
        
        try {
            deleteDirectory(path);
        } catch (Exception e) {
            // Ignore cleanup errors
        }
    }
    
    private void deleteDirectory(Path directory) throws IOException {
        if (!Files.exists(directory)) {
            return;
        }
        
        try (Stream<Path> walk = Files.walk(directory)) {
            walk.sorted((a, b) -> b.compareTo(a))
                .forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException ignore) {}
                });
        }
    }
    
    public List<String> getRepositoryFiles(String repositoryPath) throws IOException {
        Path repoPath = Paths.get(repositoryPath);
        if (!Files.exists(repoPath)) {
            throw new AppException(
                CodeGraderMessages.FILE_READ_FAILED_CODE,
                CodeGraderMessages.REPOSITORY_PATH_NOT_EXIST_MESSAGE + repositoryPath
            );
        }
        
        try (Stream<Path> paths = Files.walk(repoPath)) {
            return paths
                    .filter(Files::isRegularFile)
                    .filter(p -> !p.toString().contains(".git"))
                    .map(path -> repoPath.relativize(path).toString())
                    .collect(Collectors.toList());
        }
    }
    
    public String readFileContent(String repositoryPath, String filePath) throws IOException {
        Path fullPath = Paths.get(repositoryPath, filePath);
        if (!Files.exists(fullPath)) {
            throw new AppException(
                CodeGraderMessages.FILE_READ_FAILED_CODE,
                CodeGraderMessages.FILE_NOT_EXIST_MESSAGE + fullPath
            );
        }
        
        return Files.readString(fullPath);
    }
    
    private String extractRepoName(String repositoryUrl) {
        String[] parts = repositoryUrl.split("/");
        String lastPart = parts[parts.length - 1];
        return lastPart.replace(".git", "");
    }
}

package com.podigua.janitor.sync;

import javafx.concurrent.Service;
import javafx.concurrent.Task;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class ScanService extends Service<ScanResult> {
    private final SyncConfig config;
    private volatile boolean stopped = false;

    public ScanService(SyncConfig config) {
        this.config = config;
    }

    public void stop() {
        stopped = true;
        cancel();
    }

    @Override
    protected Task<ScanResult> createTask() {
        return new Task<>() {
            private File sourceRoot;
            private File targetRoot;

            @Override
            protected ScanResult call() throws Exception {
                File sourceDir = new File(config.getSourcePath());
                File targetDir = new File(config.getTargetPath());
                if (!sourceDir.exists() || !sourceDir.isDirectory()) {
                    throw new IllegalArgumentException("源文件夹不存在: " + config.getSourcePath());
                }
                sourceRoot = sourceDir;
                targetRoot = targetDir;
                Set<String> excludes = new HashSet<>(config.getExcludeRules());
                List<FileCompareNode> nodes = new ArrayList<>();
                scanDirectory(sourceDir, targetDir, nodes, 0, excludes);
                return new ScanResult(nodes);
            }

            private void scanDirectory(File source, File target, List<FileCompareNode> result, int depth, Set<String> excludes) {
                if (stopped) return;
                File[] sourceFiles = source.listFiles();
                File[] targetFiles = target.exists() ? target.listFiles() : null;
                String sourceRootPath = sourceRoot.getAbsolutePath();

                List<File> sFiles = sourceFiles != null ? Arrays.stream(sourceFiles).filter(f -> {
                    String relativePath = f.getAbsolutePath().substring(sourceRootPath.length()).replace('\\', '/');
                    return !isExcluded(relativePath, excludes);
                }).sorted(this::compareFiles).toList() : List.of();

                List<File> tFiles = targetFiles != null ? Arrays.stream(targetFiles).filter(f -> {
                    String relativePath = f.getAbsolutePath().substring(sourceRootPath.length()).replace('\\', '/');
                    return !isExcluded(relativePath, excludes);
                }).sorted(this::compareFiles).toList() : List.of();

                Map<String, File> targetMap = new LinkedHashMap<>();
                for (File f : tFiles) targetMap.put(f.getName(), f);
                Map<String, File> sourceMap = new LinkedHashMap<>();
                for (File f : sFiles) sourceMap.put(f.getName(), f);

                Set<String> allNames = new LinkedHashSet<>();
                allNames.addAll(sFiles.stream().map(File::getName).toList());
                allNames.addAll(tFiles.stream().map(File::getName).toList());

                for (String name : allNames) {
                    if (stopped) return;
                    File sf = sourceMap.get(name);
                    File tf = targetMap.get(name);
                    boolean isDir = (sf != null && sf.isDirectory()) || (tf != null && tf.isDirectory());

                    String sPath = sf != null ? sf.getAbsolutePath() : "";
                    String tPath = tf != null ? tf.getAbsolutePath() : "";

                    if (sf != null && tf != null) {
                        FileNodeStatus status = compareFiles(sf, tf, config.getSyncType());
                        FileCompareNode node = new FileCompareNode(name, sPath, tPath, isDir, depth);
                        node.setStatus(status);
                        if (!isDir) {
                            node.setSourceSize(formatSize(sf.length()));
                            node.setTargetSize(formatSize(tf.length()));
                        }
                        result.add(node);
                        if (isDir) {
                            scanDirectory(sf, tf, result, depth + 1, excludes);
                        }
                    } else if (sf != null) {
                        FileCompareNode node = new FileCompareNode(name, sPath, "", isDir, depth);
                        node.setStatus(FileNodeStatus.MISSING);
                        if (!isDir) node.setSourceSize(formatSize(sf.length()));
                        result.add(node);
                        if (isDir) {
                            scanDirectory(sf, new File(target, name), result, depth + 1, excludes);
                        }
                    } else {
                        // target-only: compute source path from relative path
                        String relativePath = tf.getAbsolutePath().substring(targetRoot.getAbsolutePath().length());
                        String computedSourcePath = sourceRoot.getAbsolutePath() + relativePath;
                        FileCompareNode node = new FileCompareNode(name, computedSourcePath, tPath, isDir, depth);
                        node.setStatus(FileNodeStatus.MISSING);
                        if (!isDir) node.setTargetSize(formatSize(tf.length()));
                        result.add(node);
                        if (isDir) {
                            scanDirectory(new File(source, name), tf, result, depth + 1, excludes);
                        }
                    }
                }
            }

            private boolean isExcluded(String path, Set<String> excludes) {
                for (String rule : excludes) {
                    if (matchGlob(path, rule)) return true;
                }
                return false;
            }

            private boolean matchGlob(String path, String glob) {
                String normalizedPath = path.startsWith("/") ? path.substring(1) : path;
                if (!glob.contains("*") && !glob.contains("?")) {
                    return normalizedPath.equals(glob) || normalizedPath.endsWith("/" + glob);
                }
                String regex = globToRegex(glob);
                return normalizedPath.matches(regex);
            }

            private String globToRegex(String glob) {
                if (!glob.startsWith("/") && !glob.startsWith("**")) {
                    glob = "**/" + glob;
                }
                StringBuilder regex = new StringBuilder("^");
                for (int i = 0; i < glob.length(); i++) {
                    char c = glob.charAt(i);
                    switch (c) {
                        case '*':
                            if (i + 1 < glob.length() && glob.charAt(i + 1) == '*') {
                                regex.append(".*");
                                i++;
                            } else {
                                regex.append("[^/\\\\]*");
                            }
                            break;
                        case '?':
                            regex.append("[^/\\\\]");
                            break;
                        case '.':
                        case '(':
                        case ')':
                        case '[':
                        case ']':
                        case '{':
                        case '}':
                        case '\\':
                        case '^':
                        case '$':
                        case '|':
                        case '+':
                            regex.append("\\").append(c);
                            break;
                        default:
                            regex.append(c);
                    }
                }
                regex.append("$");
                return regex.toString();
            }

            private int compareFiles(File a, File b) {
                if (a.isDirectory() != b.isDirectory()) return a.isDirectory() ? -1 : 1;
                return a.getName().compareToIgnoreCase(b.getName());
            }

            private FileNodeStatus compareFiles(File source, File target, String syncType) {
                if ("content".equals(syncType)) {
                    try {
                        byte[] s1 = Files.readAllBytes(Path.of(source.getPath()));
                        byte[] s2 = Files.readAllBytes(Path.of(target.getPath()));
                        return Arrays.equals(s1, s2) ? FileNodeStatus.SAME : FileNodeStatus.DIFF;
                    } catch (Exception e) {
                        return FileNodeStatus.DIFF;
                    }
                } else {
                    if (source.length() != target.length()) return FileNodeStatus.DIFF;
                    if (source.lastModified() != target.lastModified()) return FileNodeStatus.DIFF;
                    return FileNodeStatus.SAME;
                }
            }

            private String formatSize(long bytes) {
                if (bytes < 1024) return bytes + " B";
                if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
                if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
                return String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024));
            }
        };
    }
}

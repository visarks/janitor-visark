package com.podigua.janitor.sync;

import javafx.concurrent.Service;
import javafx.concurrent.Task;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class SyncService extends Service<Void> {
    private final List<FileCompareNode> nodes;
    private final SyncConfig config;

    public SyncService(List<FileCompareNode> nodes, SyncConfig config) {
        this.nodes = nodes;
        this.config = config;
    }

    @Override
    protected Task<Void> createTask() {
        return new Task<>() {
            @Override
            protected Void call() throws Exception {
                for (FileCompareNode node : nodes) {
                    if (isCancelled()) break;
                    if (node.isBlank() || node.getStatus() == FileNodeStatus.SAME) continue;
                    // 仅同步源到目标：跳过仅目标存在的文件
                    if (node.getSourcePath().isEmpty()) continue;
                    String sourcePath = node.getSourcePath();
                    String targetPath;
                    if (!node.getTargetPath().isEmpty()) {
                        targetPath = node.getTargetPath();
                    } else {
                        String relativePath = sourcePath.substring(config.getSourcePath().length());
                        targetPath = config.getTargetPath() + relativePath;
                    }
                    File sourceFile = new File(sourcePath);
                    File targetFile = new File(targetPath);
                    if (node.getStatus() == FileNodeStatus.MISSING) {
                        copyRecursive(sourceFile, targetFile);
                    } else if (node.getStatus() == FileNodeStatus.DIFF && !node.isDirectory()) {
                        copyFile(sourceFile, targetFile);
                    }
                }
                return null;
            }

            private void copyRecursive(File source, File target) throws IOException {
                if (source.isDirectory()) {
                    target.mkdirs();
                    File[] files = source.listFiles();
                    if (files != null) {
                        for (File f : files) {
                            copyRecursive(f, new File(target, f.getName()));
                        }
                    }
                } else {
                    copyFile(source, target);
                }
            }

            private void copyFile(File source, File target) throws IOException {
                target.getParentFile().mkdirs();
                Files.copy(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
                target.setLastModified(source.lastModified());
            }
        };
    }
}

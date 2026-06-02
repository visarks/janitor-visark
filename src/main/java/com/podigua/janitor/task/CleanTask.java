package com.podigua.janitor.task;

import com.podigua.janitor.lang.DataSize;
import com.podigua.janitor.lang.FileItem;
import com.podigua.janitor.utils.DateFormatUtils;
import com.podigua.janitor.utils.NumberUtils;
import javafx.concurrent.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class CleanTask extends Task<Void> {
    private static final Logger log = LoggerFactory.getLogger(CleanTask.class);
    private final File root;
    private final Consumer<FileItem> consumer;
    private final List<PathMatcher> reserved;
    private final List<PathMatcher> deleted;
    private final AtomicInteger total = new AtomicInteger(0);
    private final AtomicInteger count = new AtomicInteger(0);
    private final AtomicInteger processed = new AtomicInteger(0);

    public CleanTask(File root, List<String> includes, List<String> excludes, Consumer<FileItem> consumer) {
        this.root = root;
        this.consumer = consumer;

        FileSystem fs = FileSystems.getDefault();
        this.reserved = toMatchers(fs, includes);
        this.deleted = toMatchers(fs, excludes);
    }

    private static List<PathMatcher> toMatchers(FileSystem fs, List<String> globs) {
        List<PathMatcher> matchers = new ArrayList<>(globs.size());
        for (String glob : globs) {
            matchers.add(fs.getPathMatcher("glob:" + glob));
        }
        return matchers;
    }

    @Override
    protected Void call() throws IOException {
        File[] files = root.listFiles();
        if (files == null) return null;
        total.set(files.length);
        long time = System.currentTimeMillis();
        for (File file : files) {
            long start = System.currentTimeMillis();
            if (isCancelled()) break;

            Files.walkFileTree(file.toPath(), new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    if (isCancelled()) return FileVisitResult.TERMINATE;
                    if (dir.equals(file.toPath())) return FileVisitResult.CONTINUE;
                    return handle(dir);
                }

                @Override
                public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) {
                    if (isCancelled()) return FileVisitResult.TERMINATE;
                    return handle(path);
                }

                private FileVisitResult handle(Path path) {
                    Path relative = root.toPath().relativize(path);
                    if (isIncluded(relative)) return FileVisitResult.SKIP_SUBTREE;
                    if (isExcluded(relative)) {
                        count.getAndIncrement();
                        consumer.accept(toFileItem(path.toFile()));
                        return FileVisitResult.SKIP_SUBTREE;
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exc) {
                    return FileVisitResult.CONTINUE;
                }
            });
            this.updateProgress(processed.getAndIncrement(), total.get());
            String message = file.getName() + ",处理完成,耗时 " + NumberUtils.divide((System.currentTimeMillis() - start), 1000, 3) + " 秒,已完成:" + NumberUtils.divide(processed.get() * 100, total.get(), 2) + "%";
            log.info(message);
            updateMessage(message);
        }
        String message = String.format("扫描完成,耗时 %s 秒,扫描到待删除文件 %s 个", NumberUtils.divide((System.currentTimeMillis() - time), 1000, 3), count.get());
        log.info(message);
        updateMessage(message);
        return null;
    }

    private boolean isIncluded(Path relativePath) {
        for (PathMatcher m : reserved) {
            if (m.matches(relativePath)) return true;
        }
        return false;
    }

    private boolean isExcluded(Path relativePath) {
        for (PathMatcher m : deleted) {
            if (m.matches(relativePath)) return true;
        }
        return false;
    }

    private FileItem toFileItem(File file) {
        FileItem item = new FileItem();
        item.setFilename(root.toPath().relativize(file.toPath()).toString());
        item.setPath(file.getAbsolutePath());
        item.setDirectory(file.isDirectory());
        item.setSize(file.isDirectory() ? "" : DataSize.bytes(file.length()).toString());
        item.setModifyTime(DateFormatUtils.format(new Date(file.lastModified())));
        return item;
    }
}

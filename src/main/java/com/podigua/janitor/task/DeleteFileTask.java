package com.podigua.janitor.task;

import com.podigua.janitor.lang.FileItem;
import com.podigua.janitor.utils.FileUtils;
import com.podigua.janitor.utils.NumberUtils;
import javafx.concurrent.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.List;
import java.util.function.Consumer;

public class DeleteFileTask extends Task<Void> {
    private static final Logger logger = LoggerFactory.getLogger(DeleteFileTask.class);
    private final List<FileItem> files;
    private final Consumer<FileItem> consumer;

    public DeleteFileTask(List<FileItem> files, Consumer<FileItem> consumer) {
        this.files = files;
        this.consumer = consumer;
    }

    @Override
    protected Void call() throws Exception {
        int count = 0;
        long start = System.currentTimeMillis();
        for (FileItem file : files) {
            if (isCancelled()) {
                logger.info("删除任务被取消");
                return null;
            }
            FileUtils.delete(new File(file.getPath()));
            consumer.accept(file);
            String message = "文件 " + file.getFilename() + " 删除成功";
            updateMessage(message);
            updateProgress(++count, files.size());
        }
        long end = System.currentTimeMillis();
        if(!isCancelled()){
            updateMessage("删除完成，耗时 " + NumberUtils.divide((end - start), 1000, 3) + " 秒");
            updateProgress(++count, files.size());
        }

        return null;
    }
}

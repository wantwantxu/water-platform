package com.bixww.geosuite.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FileUtil {
    static final Logger log = LoggerFactory.getLogger(FileUtil.class);
    /**
     * 读取已处理的文件列表
     * @return 已处理的文件列表
     */
    public static List<String> readProcessedFiles(String processedFile) {
        log.debug("start read processedFile");
        List<String> processedFiles = new ArrayList<>();
        File recordFile = new File(processedFile);
        if (recordFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(recordFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    log.debug("read content：" + line);
                    processedFiles.add(line);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return processedFiles;
    }


    /**
     * 写入处理记录并保留最后recodeNum条记录
     * @param content 新记录内容（如文件路径）
     * @param processedFile 文件路径
     */
    public static synchronized void writeProcessedFile(String content, String processedFile, int recodeNum) {
        log.debug("start write processedFile");
        Path filePath = Paths.get(processedFile);
        Path parentDir = filePath.getParent();

        // 创建父目录（如果不存在）
        if (parentDir != null && !Files.exists(parentDir)) {
            try {
                log.debug("createDirectories：" + parentDir);
                Files.createDirectories(parentDir);
            } catch (IOException e) {
                log.error("Failed to create directories: " + parentDir, e);
                return;
            }
        }

        // 读取现有记录
        List<String> existingLines = new ArrayList<>();
        if (Files.exists(filePath)) {
            try (BufferedReader reader = new BufferedReader(new FileReader(filePath.toFile()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    existingLines.add(line);
                }
            } catch (IOException e) {
                log.error("Failed to read existing file: " + filePath, e);
                return;
            }
        }

        // 添加新记录并保留最后N条
        existingLines.add(content);
        if (existingLines.size() > recodeNum) {
            existingLines = existingLines.subList(existingLines.size() - recodeNum, existingLines.size());
        }

        // 覆盖写入文件
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()))) {
            for (String line : existingLines) {
                writer.write(line);
                writer.newLine();
            }
            log.debug("Successfully wrote {} lines to file", existingLines.size());
        } catch (IOException e) {
            log.error("Failed to write to file: " + filePath, e);
        }
    }


    /**
     * 清理30天前的数据
     */
    private void cleanProcessedFiles(String outputPath) {
        /*List<String> validFiles = new ArrayList<>();
        Date now = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.add(Calendar.DAY_OF_MONTH, -30);
        Date oneWeekAgo = calendar.getTime();

        for (String fileRecord : processedFiles) {
            try {
                String[] parts = fileRecord.split(",");
                if (parts.length == 2) {
                    String fileName = parts[0];
                    Date processTime = DATE_FORMAT.parse(parts[1]);
                    if (processTime.after(oneWeekAgo)) {
                        validFiles.add(fileRecord);
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        FileUtil.writeProcessedFile(validFiles);*/
    }


    public static synchronized void removeOldFiles(String outputPath,int hour) {
        File dir = new File(outputPath);
        if (dir.exists() && dir.isDirectory()) {
            long beforHour = System.currentTimeMillis() - hour * 60 * 60 * 1000; // 24 小时前的时间戳
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile() && file.lastModified() < beforHour) {
                        if (!file.delete()) {
                            log.warn("[nc] 删除文件失败: {}", file.getAbsolutePath());
                        } else {
                            log.info("[nc] 成功删除文件: {}", file.getAbsolutePath());
                        }
                    }
                }
            }
        }
    }
}

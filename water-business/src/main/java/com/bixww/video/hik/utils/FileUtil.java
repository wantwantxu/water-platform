package com.bixww.video.hik.utils;

import com.bixww.xcommon.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.YearMonth;

public class FileUtil {
    private static final Logger log = LoggerFactory.getLogger(FileUtil.class);
    public static String mkdirByTime(String rootPath,String path) {
        // 获取当前年份和月份
        YearMonth yearMonth = YearMonth.now();
        int year = yearMonth.getYear();
        int month = yearMonth.getMonthValue();

        if(StringUtils.isBlank(rootPath))rootPath = "";
        // 构建目标文件夹路径
        String folderName = path + '/' + +year + "-" + String.format("%02d", month); // 格式化为两位数的月份
        Path folderPath = Paths.get(rootPath+folderName);

        // 检查文件夹是否已存在
        if (Files.exists(folderPath)) {
            System.out.println("文件夹已存在: " + rootPath+folderName);
        } else {
            // 创建文件夹
            try {
                mkdir(rootPath+folderName);
                System.out.println("文件夹已创建: " + rootPath+folderName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return folderName;
    }

    public static void mkdir(String path) {
        if (StringUtils.isBlank(path))
            return;
        path = path.replace("\\", "/");
        String[] s = path.split("/");
        if (s[s.length - 1].indexOf(".") >= 0) {
            path = path.substring(0, path.lastIndexOf("/"));
        }
        File file = new File(path);
        if (!file.exists()) {
            log.info("创建目录:" + path);
            file.mkdirs();
        }
    }


    public static String uploadFile(MultipartFile file, String path, String fileName) {
        try {
            if (isExist(path + fileName))
                delete(path + fileName);
            file.transferTo(new File(path + fileName));
            return fileName;
        } catch (IllegalStateException | IOException e) {
            log.debug(e.getMessage());
            return null;
        }
    }


    public static void downloadImageByUrl(String imageUrl, String destinationFile) {

        try  {
            URL url = new URL(imageUrl);
            if("https".equalsIgnoreCase(url.getProtocol())){
                SslUtils.ignoreSsl();
            }
            //不添加工具类,下面一行会开始报错
            DataInputStream in = new DataInputStream(url.openStream());
//            InputStream in = url.openStream();
            FileOutputStream out = new FileOutputStream(destinationFile);
            byte[] buffer = new byte[4096];
            int n;
            while ((n = in.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }
            if(out!=null) out.close();
            if(in!=null) in.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean isExist(String path) {
        boolean boo = new File(path).exists();
        return boo;
    }

    public static void delete(String path) {

        File file = new File(path);
        if (!file.exists()) {
            log.info("路径不存在:" + path);
            return;
        }

        if (file.isFile()) {
            log.info("路径不存在:" + path);
            file.delete();
        } else {
            for (File f : file.listFiles()) {
                delete(f.getPath());
            }
            log.info("路径不存在:" + path);
            file.delete();
        }
    }

    public static boolean deleteFile(String path, String fileName) {
        try {
            if (StringUtils.isBlank(fileName)) {
                log.info("删除文件不能为空!");
                return false;
            }
            if (isExist(path + fileName))
                delete(path + fileName);
            return true;
        } catch (Exception e) {
            log.debug(e.getMessage(), "删除上传文件失败,文件名:" + fileName);
            return false;
        }
    }
}

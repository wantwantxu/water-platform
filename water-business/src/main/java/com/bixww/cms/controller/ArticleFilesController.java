package com.bixww.cms.controller;

import com.bixww.cms.mapper.SsArticleFilesMapper;
import com.bixww.cms.model.SsArticleFiles;
import com.bixww.xcommon.util.DateUtils;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Api(tags = "articleFiles", description = "文章附件")
@RestController
@RequestMapping(value = "/wxadmin/articleFiles")
public class ArticleFilesController {

    @Resource
    private SsArticleFilesMapper articleFilesMapper;

    @Value("${file.download.path}")
    private String downloadPath;

    @ApiOperation("附件上传")
    @PostMapping("/upload")
    public CommonResult<Map<String, Object>> upload(@RequestPart("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return CommonResult.failed("文件为空");
        }
        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.matches(".*\\.[A-Za-z0-9]{1,10}")) {
            ext = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
        }
        String savedName = UUID.randomUUID().toString().replace("-", "") + ext;
        String relativeDir = "/article/";
        String relativePath = relativeDir + savedName;
        File dest = null;
        try {
            File baseDir = new File(downloadPath).getCanonicalFile();
            File articleDir = new File(baseDir, "article").getCanonicalFile();
            if (!articleDir.getPath().startsWith(baseDir.getPath() + File.separator)) {
                return CommonResult.failed("文件保存目录非法");
            }
            dest = new File(articleDir, savedName).getCanonicalFile();
            if (!dest.getPath().startsWith(articleDir.getPath() + File.separator)) {
                return CommonResult.failed("文件名非法");
            }
            if (!articleDir.exists() && !articleDir.mkdirs()) {
                return CommonResult.failed("创建上传目录失败");
            }
            try (InputStream in = file.getInputStream(); OutputStream out = new FileOutputStream(dest)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }
        } catch (IOException e) {
            if (dest != null) {
                try {
                    dest.delete();
                } catch (Exception ignored) {
                }
            }
            e.printStackTrace();
            return CommonResult.failed("文件保存失败");
        }

        SsArticleFiles entity = new SsArticleFiles();
        String id = UUID.randomUUID().toString().replace("-", "");
        entity.setId(id);
        entity.setTitle(originalName);
        entity.setFilePath(relativePath);
        entity.setType(ext);
        entity.setCreateTime(DateUtils.now());
        try {
            if (articleFilesMapper.insert(entity) <= 0) {
                throw new IllegalStateException("附件元数据保存失败");
            }
        } catch (RuntimeException e) {
            dest.delete();
            throw e;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("filePath", relativePath);
        result.put("fileName", originalName);
        return CommonResult.success(result);
    }

    @ApiOperation("附件详情")
    @RequestMapping("/get")
    public CommonResult<SsArticleFiles> get(@RequestParam("id") String id) {
        return CommonResult.success(articleFilesMapper.selectById(id));
    }
}

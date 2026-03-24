package org.example.springboot.controller;

import cn.hutool.core.io.FileUtil;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import org.example.springboot.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;

@RestController
@RequestMapping("/file")
public class FileController {

    // 移除无用的 AopAutoConfiguration 注入（核心修复，避免Spring装配异常）
    @Value("${server.port}")
    String port;

    private static final String ROOT_PATH =  System.getProperty("user.dir") + File.separator + "files";

    // 空构造器（删除原有带AopAutoConfiguration的构造器）
    public FileController() {
    }

    /**
     * 文件上传
     */
    @PostMapping("/upload")
    public Result upload(MultipartFile file) throws IOException {
        // 适配你的Result：调用 error(String msg, String code) 方法（msg在前，code在后）
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空", Result.ERROR); // 严格匹配你的方法参数顺序
        }

        // 文件的原始名称，例如xxx.png
        String originalFilename = file.getOriginalFilename();
        // xxx
        String mainName = FileUtil.mainName(originalFilename);
        // png
        String extName = FileUtil.extName(originalFilename);
        if (!FileUtil.exist(ROOT_PATH)) {
            // 如果当前文件的父级目录不存在，就创建
            FileUtil.mkdir(ROOT_PATH);
        }
        // 如果当前上传的文件已经存在了，那么这个时候我就要重名一个文件名称
        if (FileUtil.exist(ROOT_PATH + File.separator + originalFilename)) {
            originalFilename = System.currentTimeMillis() + "_" + mainName + "." + extName;
        }
        File saveFile = new File(ROOT_PATH + File.separator + originalFilename);
        // 存储文件到本地的磁盘里面去
        file.transferTo(saveFile);
        // 文件地址
        String url = "http://localhost:" + port + "/file/download?fileName=" + originalFilename;
        return Result.success(url);
    }

    /**
     * 下载文件
     */
    @GetMapping("/download")
    public void download(@RequestParam String fileName, HttpServletResponse response) {
        try {
            // 1. 先设置响应头，避免流写入后再设置导致异常
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition",
                    "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));

            // 2. 构建文件路径
            String filePath = ROOT_PATH + File.separator + fileName;
            File file = new File(filePath);

            // 3. 文件不存在，直接返回404
            if (!file.exists() || !file.isFile()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            // 4. 读取文件字节
            byte[] bytes = FileUtil.readBytes(filePath);

            // 5. 写入响应流，使用try-with-resources自动关闭
            try (ServletOutputStream outputStream = response.getOutputStream()) {
                outputStream.write(bytes);
                outputStream.flush();
            }
        } catch (Exception e) {
            // 6. 打印详细错误日志，便于定位
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
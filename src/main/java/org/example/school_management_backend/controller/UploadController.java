package org.example.school_management_backend.controller;

import org.example.school_management_backend.excel.DTO.ExcelPreviewDTO;
import org.example.school_management_backend.excel.ExcelImportStrategy;
import org.example.school_management_backend.service.ExcelValidationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Map;
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/excel")
public class UploadController {

    private final ExcelValidationService excelValidationService;
    private final Map<String, ExcelImportStrategy> strategyMap;

    public UploadController(ExcelValidationService excelValidationService, Map<String, ExcelImportStrategy> strategyMap) {
        this.excelValidationService = excelValidationService;
        this.strategyMap = strategyMap;
    }

    /**
     * 1. 改变后的上传接口：只做校验和返回预览数据，不保存文件
     */
    @PostMapping("/preview/{type}")
    public ResponseEntity<?> previewFile(@PathVariable("type") String type, @RequestParam("myFile") MultipartFile file) {
        ExcelImportStrategy strategy = strategyMap.get(type + "ExcelStrategy");
        if (strategy == null) {
            return ResponseEntity.badRequest().body("Unsupported import type: " + type);
        }

        // 校验模板与数据格式
        String validationResult = excelValidationService.validateTemplate(file, strategy);
        if (!"VALID".equals(validationResult)) {
            return ResponseEntity.badRequest().body(validationResult);
        }

        try {
            // 解析并返回给前端用于展示
            ExcelPreviewDTO previewData = excelValidationService.parseForPreview(file, strategy);
            return ResponseEntity.ok(previewData);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("解析 Excel 失败: " + e.getMessage());
        }
    }
    @PostMapping("/confirm/{type}")
    public ResponseEntity<String> confirmImport(
            @PathVariable("type") String type,
            @RequestBody Map<String, Object> payload) {

        // 从请求体中提取参数
        String course = (String) payload.get("course");
        String grade = (String) payload.get("grade");
        String semester = (String) payload.get("semester");

        // 提取预览的表格数据
        Map<String, Object> previewDataMap = (Map<String, Object>) payload.get("previewData");

        System.out.println("收到入库请求 -> 课程: " + course + ", 年级: " + grade + ", 学期: " + semester);

        try {
            // TODO: 根据 course, grade, semester 和数据行数，安全执行批量数据库插入操作
            return ResponseEntity.ok("数据已成功导入到 [" + grade + " - " + semester + " - " + course + "] 课程中！");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("入库失败: " + e.getMessage());
        }
    }

    @GetMapping("/download/{type}")
    public ResponseEntity<Resource> downloadTemplate(@PathVariable("type") String type) {
        try {
            // 根据不同的类型，去 static 目录下找对应的文件，如 static/attendance_template.xlsx
            String templatePath = "static/" + type + "_template.xlsx";
            Resource resource = new ClassPathResource(templatePath);

            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            String downloadFileName = type + "_template.xlsx";

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + downloadFileName + "\"")
                    .body(resource);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}
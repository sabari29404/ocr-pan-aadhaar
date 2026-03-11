package com.example.ocr_integration_service.controller;

import com.example.ocr_integration_service.entity.AadhaarOcrEntity;
import com.example.ocr_integration_service.entity.PanOcrEntity;
import com.example.ocr_integration_service.service.PanOcrImpl;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;

@RestController
@RequestMapping("/ocr/pan")
public class PanController {

    private final PanOcrImpl panOcrImpl;

    public PanController(PanOcrImpl panOcrImpl) {
        this.panOcrImpl = panOcrImpl;
    }

    @GetMapping("/health")
    public String check() {
        return "OCR Service Working";
    }

    @PostMapping("/extract")
    public PanOcrEntity extractAndSave(@RequestParam("file") MultipartFile file) {

        try {
            File convFile = new File(System.getProperty("java.io.tmpdir")
                    + file.getOriginalFilename());
            FileOutputStream fos = new FileOutputStream(convFile);
            fos.write(file.getBytes());
            fos.close();

            return panOcrImpl.extractAndSave(convFile);

        } catch (Exception e) {
            throw new RuntimeException("File Processing Failed", e);
        }
    }
}

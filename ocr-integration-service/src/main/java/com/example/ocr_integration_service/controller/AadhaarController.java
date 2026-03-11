package com.example.ocr_integration_service.controller;

import com.example.ocr_integration_service.entity.AadhaarOcrEntity;
import com.example.ocr_integration_service.service.AadhaarOcrImpl;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;

@RestController
@RequestMapping("/ocr/ac")
public class AadhaarController {

    private final AadhaarOcrImpl aadhaarOcrImpl;

    public AadhaarController(AadhaarOcrImpl aadhaarOcrImpl) {
        this.aadhaarOcrImpl = aadhaarOcrImpl;
    }

    @GetMapping("/health")
    public String check() {
        return "OCR Service Working";
    }


    @PostMapping("/extract")
    public AadhaarOcrEntity extractAndSave(@RequestParam("file") MultipartFile file) {

        try {
            File convFile = new File(System.getProperty("java.io.tmpdir")
                    + file.getOriginalFilename());
            FileOutputStream fos = new FileOutputStream(convFile);
            fos.write(file.getBytes());
            fos.close();

            return aadhaarOcrImpl.extractAndSave(convFile);

        } catch (Exception e) {
            throw new RuntimeException("File Processing Failed", e);
        }
    }
}

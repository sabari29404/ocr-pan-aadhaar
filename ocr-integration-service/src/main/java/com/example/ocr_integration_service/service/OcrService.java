package com.example.ocr_integration_service.service;

import com.example.ocr_integration_service.entity.AadhaarOcrEntity;

import java.io.File;
import java.util.Map;

public interface OcrService {

    Map<String, String> extractSpecificData(File file);

    AadhaarOcrEntity extractAndSave(File file);

    Map<String, String> parseFields(String text);
}

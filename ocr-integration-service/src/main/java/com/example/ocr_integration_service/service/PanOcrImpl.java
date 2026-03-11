package com.example.ocr_integration_service.service;

import com.example.ocr_integration_service.entity.AadhaarOcrEntity;
import com.example.ocr_integration_service.entity.PanOcrEntity;
import com.example.ocr_integration_service.repository.AadhaarOcrRepo;
import com.example.ocr_integration_service.repository.PanOcrRepo;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PanOcrImpl{

    @Value("${tesseract.datapath}")
    private String datapath;

    private final PanOcrRepo panOcrRepo;
    private final ImagePreprocessor imagePreprocessor;

    public PanOcrImpl(PanOcrRepo panOcrRepo,
                      ImagePreprocessor imagePreprocessor) {
        this.panOcrRepo = panOcrRepo;
        this.imagePreprocessor = imagePreprocessor;
    }

    // Extract PAN card fields
    public Map<String, String> extractSpecificData(File file) {
        try {
            File processedFile = imagePreprocessor.preprocess(file);

            ITesseract tesseract = new Tesseract();
            tesseract.setDatapath(datapath);
            tesseract.setLanguage("eng"); // PAN cards are usually English
            tesseract.setPageSegMode(6);
            tesseract.setOcrEngineMode(1);

            String rawText = tesseract.doOCR(processedFile);

            return parseFields(rawText);

        } catch (Exception e) {
            throw new RuntimeException("OCR Failed", e);
        }
    }

    // Extract and save PAN details
    public PanOcrEntity extractAndSave(File file) {
        Map<String, String> extractedData = extractSpecificData(file);

        PanOcrEntity data = new PanOcrEntity();
        data.setName(extractedData.get("Name"));
        data.setPanNumber(extractedData.get("PANNumber"));
        data.setFatherName(extractedData.get("FatherName"));
        data.setDob(extractedData.get("DOB"));

        return panOcrRepo.save(data);
    }

    // Parse text to extract PAN fields
    public Map<String, String> parseFields(String text) {

        Map<String, String> data = new HashMap<>();
        text = text.replaceAll("[|\"'=]", " ");

        // PAN Number pattern: 5 letters + 4 digits + 1 letter
        Pattern panPattern = Pattern.compile("\\b[A-Z]{5}\\d{4}[A-Z]{1}\\b");
        Matcher panMatcher = panPattern.matcher(text);
        if (panMatcher.find()) {
            data.put("PANNumber", panMatcher.group());
        }

        // DOB pattern: dd/mm/yyyy
        Pattern dobPattern = Pattern.compile("\\b\\d{2}/\\d{2}/\\d{4}\\b");
        Matcher dobMatcher = dobPattern.matcher(text);
        if (dobMatcher.find()) {
            data.put("DOB", dobMatcher.group());
        }

        // Extract Name and Father's Name
        String[] lines = text.split("\\n");

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();

            // Name is usually the line before DOB
            if (line.matches("\\d{2}/\\d{2}/\\d{4}") && i > 0) {
                String nameLine = lines[i - 1].replaceAll("[^a-zA-Z ]", "").trim();
                if (nameLine.length() > 3) {
                    data.put("Name", nameLine);
                }
            }

            // Father's Name: usually the line after Name
            if (line.equalsIgnoreCase(data.get("Name")) && i + 1 < lines.length) {
                String fatherLine = lines[i + 1].replaceAll("[^a-zA-Z ]", "").trim();
                if (fatherLine.length() > 3) {
                    data.put("FatherName", fatherLine);
                }
            }
        }

        return data;
    }
}

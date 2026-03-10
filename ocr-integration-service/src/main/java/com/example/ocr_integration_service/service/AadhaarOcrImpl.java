package com.example.ocr_integration_service.service;

import com.example.ocr_integration_service.entity.AadhaarOcrEntity;
import com.example.ocr_integration_service.repository.AadhaarOcrRepo;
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
public class AadhaarOcrImpl implements OcrService {

    @Value("${tesseract.datapath}")
    private String datapath;

    private final AadhaarOcrRepo aadhaarOcrRepo;
    private final ImagePreprocessor imagePreprocessor;

    public AadhaarOcrImpl(AadhaarOcrRepo aadhaarOcrRepo,
                          ImagePreprocessor imagePreprocessor) {

        this.aadhaarOcrRepo = aadhaarOcrRepo;
        this.imagePreprocessor = imagePreprocessor;
    }

    public Map<String, String> extractSpecificData(File file) {
        try {

            // preprocess image
            File processedFile = imagePreprocessor.preprocess(file);

            ITesseract tesseract = new Tesseract();
            tesseract.setDatapath(datapath);
            tesseract.setLanguage("eng+hin");
            tesseract.setPageSegMode(6);
            tesseract.setOcrEngineMode(1);

            String rawText = tesseract.doOCR(processedFile);

            return parseFields(rawText);

        } catch (Exception e) {
            throw new RuntimeException("OCR Failed", e);
        }
    }

    public AadhaarOcrEntity extractAndSave(File file) {

        Map<String, String> extractedData = extractSpecificData(file);

        AadhaarOcrEntity data = new AadhaarOcrEntity();
        data.setName(extractedData.get("Name"));
        data.setDob(extractedData.get("DOB"));
        data.setGender(extractedData.get("Gender"));
        data.setAadhaar_number(extractedData.get("AadhaarNumber"));

        return aadhaarOcrRepo.save(data);
    }

    public Map<String, String> parseFields(String text) {

        Map<String, String> data = new HashMap<>();

        // Clean OCR text
        text = text.replaceAll("[|\"'=]", " ");

        // Aadhaar number
        Pattern aadhaarPattern = Pattern.compile("\\b\\d{4}\\s?\\d{4}\\s?\\d{4}\\b");
        Matcher aadhaarMatcher = aadhaarPattern.matcher(text);
        if (aadhaarMatcher.find()) {
            data.put("AadhaarNumber", aadhaarMatcher.group());
        }

        // DOB
        Pattern dobPattern = Pattern.compile("\\b\\d{2}/\\d{2}/\\d{4}\\b");
        Matcher dobMatcher = dobPattern.matcher(text);
        if (dobMatcher.find()) {
            data.put("DOB", dobMatcher.group());
        }

        // Gender
        Pattern genderPattern = Pattern.compile("\\b(Male|Female)\\b", Pattern.CASE_INSENSITIVE);
        Matcher genderMatcher = genderPattern.matcher(text);
        if (genderMatcher.find()) {

            String gender = genderMatcher.group();
            gender = gender.substring(0, 1).toUpperCase() + gender.substring(1).toLowerCase();

            data.put("Gender", gender);
        }

        // Name detection
        String[] lines = text.split("\\n");

        for (int i = 0; i < lines.length; i++) {

            String line = lines[i].trim();

            if (line.toLowerCase().contains("dob") && i > 0) {

                String name = lines[i - 1]
                        .replaceAll("[^a-zA-Z ]", "")
                        .trim();

                if (name.length() > 3) {
                    data.put("Name", name);
                }
            }
        }

        return data;
    }
}

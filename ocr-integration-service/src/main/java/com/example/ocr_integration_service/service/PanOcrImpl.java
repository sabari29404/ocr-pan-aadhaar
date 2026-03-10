//package com.example.ocr_integration_service.service;
//
//import com.example.ocr_integration_service.entity.AadhaarOcrEntity;
//import com.example.ocr_integration_service.repository.AadhaarOcrRepo;
//import net.sourceforge.tess4j.ITesseract;
//import net.sourceforge.tess4j.Tesseract;
//import org.springframework.beans.factory.annotation.Value;
//
//import java.io.File;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;
//
//public class PanOcrImpl {
//
//    @Value("${tesseract.datapath}")
//    private String datapath;
//
//    private final AadhaarOcrRepo aadhaarOcrRepo;
//    private final ImagePreprocessor imagePreprocessor;
//
//    public PanOcrImpl(AadhaarOcrRepo aadhaarOcrRepo,
//                      ImagePreprocessor imagePreprocessor) {
//        this.aadhaarOcrRepo = aadhaarOcrRepo;
//        this.imagePreprocessor = imagePreprocessor;
//    }
//
//    public Map<String, String> extractSpecificData(File file) {
//
//        try {
//
//            // Step 1: Preprocess Image
//            File processedFile = imagePreprocessor.preprocess(file);
//
//            // Step 2: Configure Tesseract
//            ITesseract tesseract = new Tesseract();
//            tesseract.setDatapath(datapath);
//            tesseract.setLanguage("eng");
//
//            tesseract.setPageSegMode(6);
//            tesseract.setOcrEngineMode(1);
//
//            // Improve OCR accuracy
//            tesseract.setTessVariable("tessedit_char_whitelist",
//                    "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789/ ");
//
//            // Step 3: Extract OCR Text
//            String rawText = tesseract.doOCR(processedFile);
//
//            return parseFields(rawText);
//
//        } catch (Exception e) {
//            throw new RuntimeException("PAN OCR Failed", e);
//        }
//    }
//
//    public AadhaarOcrEntity extractAndSave(File file) {
//
//        Map<String, String> extractedData = extractSpecificData(file);
//
//        AadhaarOcrEntity data = new AadhaarOcrEntity();
//
//        data.setName(extractedData.get("Name"));
//        data.setFathersName(extractedData.get("FathersName"));
//        data.setDob(extractedData.get("DOB"));
//        data.setPanNumber(extractedData.get("PanNumber"));
//
//        return ocrDataRepository.save(data);
//    }
//
//    private Map<String, String> parseFields(String text) {
//
//        Map<String, String> data = new HashMap<>();
//
//        // Clean OCR noise
//        text = text.replaceAll("[|\"'=]", " ");
//
//        // PAN Number
//        Pattern panPattern = Pattern.compile("\\b[A-Z]{5}[0-9]{4}[A-Z]\\b");
//        Matcher panMatcher = panPattern.matcher(text);
//
//        if (panMatcher.find()) {
//            data.put("PanNumber", panMatcher.group());
//        }
//
//        // DOB
//        Pattern dobPattern = Pattern.compile("\\b\\d{2}/\\d{2}/\\d{4}\\b");
//        Matcher dobMatcher = dobPattern.matcher(text);
//
//        if (dobMatcher.find()) {
//            data.put("DOB", dobMatcher.group());
//        }
//
//        // Extract Name & Father's Name
//        String[] lines = text.split("\\n");
//
//        for (int i = 0; i < lines.length; i++) {
//
//            String line = lines[i].trim();
//
//            if (line.matches("\\d{2}/\\d{2}/\\d{4}") && i >= 2) {
//
//                String fathersName = lines[i - 1]
//                        .replaceAll("[^A-Z ]", "")
//                        .trim();
//
//                String name = lines[i - 2]
//                        .replaceAll("[^A-Z ]", "")
//                        .trim();
//
//                if (!name.isEmpty())
//                    data.put("Name", name);
//
//                if (!fathersName.isEmpty())
//                    data.put("FathersName", fathersName);
//            }
//        }
//
//        return data;
//    }
//}

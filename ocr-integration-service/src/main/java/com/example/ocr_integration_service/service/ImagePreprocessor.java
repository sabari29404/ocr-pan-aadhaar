package com.example.ocr_integration_service.service;


import nu.pattern.OpenCV;
import org.opencv.core.Mat;
import org.opencv.core.Size;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class ImagePreprocessor {

    static {
        OpenCV.loadLocally();
    }

    public static File preprocess(File inputFile) {

        Mat image = Imgcodecs.imread(inputFile.getAbsolutePath());

        // Convert to grayscale
        Mat gray = new Mat();
        Imgproc.cvtColor(image, gray, Imgproc.COLOR_BGR2GRAY);

        // Resize
        Mat resized = new Mat();
        Imgproc.resize(gray, resized, new Size(), 2, 2);

        // Remove noise
        Mat blurred = new Mat();
        Imgproc.GaussianBlur(resized, blurred, new Size(5,5), 0);

        // Threshold
        Mat threshold = new Mat();
        Imgproc.threshold(blurred, threshold, 0, 255,
                Imgproc.THRESH_BINARY + Imgproc.THRESH_OTSU);

        File output = new File("processed.png");
        Imgcodecs.imwrite(output.getAbsolutePath(), threshold);

        return output;
    }
}

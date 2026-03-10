package com.example.ocr_integration_service.repository;

import com.example.ocr_integration_service.entity.AadhaarOcrEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AadhaarOcrRepo extends JpaRepository<AadhaarOcrEntity,Long> {
}

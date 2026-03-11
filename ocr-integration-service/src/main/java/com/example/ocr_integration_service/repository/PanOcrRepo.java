package com.example.ocr_integration_service.repository;

import com.example.ocr_integration_service.entity.PanOcrEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PanOcrRepo extends JpaRepository<PanOcrEntity,Long> {

}

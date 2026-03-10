package com.example.ocr_integration_service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "aadhaar_data")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AadhaarOcrEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String dob;
    private String gender;
    private String aadhaar_number;
}

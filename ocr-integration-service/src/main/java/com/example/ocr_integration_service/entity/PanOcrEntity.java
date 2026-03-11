package com.example.ocr_integration_service.entity;

import jakarta.persistence.*;
import lombok.*;

@Builder
@Table(name = "pan_data")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class PanOcrEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String fatherName;
    private String dob;
    private String panNumber;

}

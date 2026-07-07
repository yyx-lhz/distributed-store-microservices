package com.comp5348.email.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmailResponse {
    private Long emailId;
    private String status;
    private String message;
    private LocalDateTime sentAt;
}

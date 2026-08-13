package com.semicolon.restaurant.dto;

import com.semicolon.restaurant.entity.BranchStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

public class BranchDtos {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BranchRequest {
        @NotBlank(message = "name is required")
        private String name;

        @NotBlank(message = "address is required")
        private String address;

        private String phone;

        // Optional on create (defaults to ACTIVE); used on update.
        private BranchStatus status;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BranchResponse {
        private Long id;
        private String name;
        private String address;
        private String phone;
        private BranchStatus status;
        private LocalDateTime createdAt;
    }
}

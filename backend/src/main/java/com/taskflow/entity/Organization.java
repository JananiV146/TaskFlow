package com.taskflow.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "organizations")
public class Organization {
    
    @Id
    private String id;
    
    private String name;
    private String description;
    private String logo;
    private String website;
    private String industry;
    private String size;
    private String address;
    private String city;
    private String country;
    private String postalCode;
    private String phoneNumber;
    private String email;
    
    private Boolean active;
    private String subscriptionPlan;
    private LocalDateTime subscriptionExpiry;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private List<String> departmentIds;
    private List<String> employeeIds;
}

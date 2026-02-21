package com.example.authservice.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.couchbase.core.mapping.Document;
import org.springframework.data.couchbase.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document
public class UserDocument {

    @Id
    private String id;

    @Field
    private String email;

    @Field
    private String password;

    @Field
    private String firstName;

    @Field
    private String lastName;

    @Field
    private Set<String> roles;

    @Field
    private boolean enabled;

    @Field
    private LocalDateTime createdAt;

    @Field
    private LocalDateTime updatedAt;
}
package com.session21_mini_project.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    private Long id;
    private String username;
    private String password;
    private String fullName;
    private Role role;
    
    @Builder.Default
    private Long minTokenValidTimestamp = 0L;
    
    @Builder.Default
    private boolean active = true;
}

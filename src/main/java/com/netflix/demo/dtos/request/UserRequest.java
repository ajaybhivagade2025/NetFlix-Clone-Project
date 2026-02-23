package com.netflix.demo.dtos.request;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class UserRequest {
    private String email;
    private String password;
    private String fullName;
    private String role;
    private Boolean active;
}

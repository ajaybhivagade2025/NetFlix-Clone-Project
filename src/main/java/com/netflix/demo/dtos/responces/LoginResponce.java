package com.netflix.demo.dtos.responces;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class LoginResponce {

    private String token;
    private String email;
    private String fullName;
    private String role;

}

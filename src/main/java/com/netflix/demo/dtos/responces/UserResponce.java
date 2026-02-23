package com.netflix.demo.dtos.responces;

import com.netflix.demo.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponce {
    private Long id;
    private String email;
    private String fullName;
    private String role;
    private  boolean active;
    private Instant createdAt;
    private Instant updateAt;

  /*  public UserResponce(Long id, String email, String fullName, String password, Role role, boolean active, Instant createdAT, Instant updatedAt) {
    }*/

    public static  UserResponce fromEntity(User user){
        return new UserResponce(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name(),
                user.isActive(),
                user.getCreatedAT(),
                user.getUpdatedAt()
        );
    }





}

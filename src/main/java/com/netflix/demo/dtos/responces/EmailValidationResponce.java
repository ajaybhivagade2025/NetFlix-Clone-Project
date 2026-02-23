package com.netflix.demo.dtos.responces;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class EmailValidationResponce {

    private boolean exists;
    private boolean avaliable;

}

package com.sujith.meetmind.auth.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponse {
    private String name;
    private String token;
}

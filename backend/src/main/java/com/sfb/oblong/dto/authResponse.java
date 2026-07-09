package com.sfb.oblong.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class authResponse {
    private String token;
    private String name;
    private String email;   
}

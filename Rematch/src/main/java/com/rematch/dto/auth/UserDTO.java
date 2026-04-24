package com.rematch.dto.auth;

import lombok.Data;

@Data
public class UserDTO {
    private Long idUsuario;
    private String username;
    private String rol;
}
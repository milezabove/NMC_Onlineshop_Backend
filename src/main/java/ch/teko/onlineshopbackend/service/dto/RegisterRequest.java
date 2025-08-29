package ch.teko.onlineshopbackend.service.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RegisterRequest {
    private String email;
    private String password;
    private String fullName;
    private String address;

}

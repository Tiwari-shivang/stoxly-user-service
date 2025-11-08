package com.shivang.user.DTOs;

import com.shivang.user.enums.GenderEnum;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
public class UserCreateDTO {
    private String full_name, email, phone, address;
    @Enumerated(EnumType.STRING)
    private GenderEnum gender;
    private Date date_of_birth;
}

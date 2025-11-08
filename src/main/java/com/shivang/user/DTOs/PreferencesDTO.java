package com.shivang.user.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PreferencesDTO {
    private String preference_id, theme, currency;
    private Boolean enable_notifications;
}

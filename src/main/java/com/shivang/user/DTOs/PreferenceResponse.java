package com.shivang.user.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.sql.Timestamp;

@Data
@AllArgsConstructor
public class PreferenceResponse {
    private String preference_id, theme, currency;
    private Boolean enable_notifications;
    private Timestamp created_at, updated_at;
}

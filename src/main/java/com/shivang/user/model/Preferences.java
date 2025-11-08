package com.shivang.user.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CurrentTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.UUID;

@Entity
@Table(name = "preferences")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Preferences implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "preference_id")
    private UUID preferenceId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "user_id")
    private UserModel user;
    private String theme, currency_preference;
    @Column(name = "notification_enabled")
    private Boolean notificationEnabled;
    @CurrentTimestamp
    @Column(name = "created_at")
    private Timestamp createdAt;
    @CurrentTimestamp
    @Column(name = "updated_at")
    private Timestamp updatedAt;
}

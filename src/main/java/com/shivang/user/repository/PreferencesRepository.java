package com.shivang.user.repository;

import com.shivang.user.model.Preferences;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface PreferencesRepository extends JpaRepository<Preferences, UUID> {
    @Query(
            """
                    Select p from Preferences p where p.user.userId = :user_id
                    """
    )
    Preferences getMyPreference(@Param("user_id") UUID user_id);
}

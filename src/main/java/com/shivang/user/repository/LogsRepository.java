package com.shivang.user.repository;

import com.shivang.user.model.Logs;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LogsRepository extends JpaRepository<Logs, UUID> {
}

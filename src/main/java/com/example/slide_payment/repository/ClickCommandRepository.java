package com.example.slide_payment.repository;

import com.example.slide_payment.entity.ClickCommand;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClickCommandRepository extends JpaRepository<ClickCommand, Integer> {
}

package com.crm.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crm.entity.Tpa;

public interface TpaRepository extends JpaRepository<Tpa, Long> {
    List<Tpa> findByActiveTrueOrderByPriorityAsc();
}
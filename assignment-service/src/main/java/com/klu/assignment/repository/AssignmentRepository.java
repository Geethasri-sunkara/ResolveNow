package com.klu.assignment.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.assignment.entity.Assignment;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
}
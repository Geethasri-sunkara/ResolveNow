package com.klu.complaint.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.klu.complaint.entity.Complaint;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
}
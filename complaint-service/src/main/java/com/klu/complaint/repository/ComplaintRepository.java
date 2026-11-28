
package com.klu.complaint.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klu.complaint.entity.Complaint;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    // Fetch complaints belonging to a particular user
    List<Complaint> findByUserId(Long userId);

}

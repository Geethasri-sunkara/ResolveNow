package com.klu.complaint.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "ASSIGNMENT-SERVICE")
public interface AssignmentClient {

    @PostMapping("/assignments")
    Map<String, Object> createAssignment(
            @RequestBody Map<String, Object> assignment);
}
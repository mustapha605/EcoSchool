package com.awd.challenge.feignClient;

import com.awd.challenge.dto.SchoolClassDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Declarative HTTP client to the SCHOOL-CLASS-SERVICE microservice.
 * name = the service name registered in Eureka: no host or port here,
 * Eureka + Spring Cloud LoadBalancer resolve it to an instance (e.g. localhost:8081).
 */
@FeignClient(name = "SCHOOL-CLASS-SERVICE")
public interface SchoolClassClient {

    // Must match the exact path exposed by SchoolClassController
    @GetMapping("/api/classes/{id}")
    SchoolClassDto findById(@PathVariable("id") Long id);
}

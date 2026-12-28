package com.awd.quiz.client;

import com.awd.quiz.dto.PupilClientResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "school-class-service")
public interface SchoolClassClient {

    @GetMapping("/api/pupils/{id}")
    PupilClientResponse getPupil(@PathVariable("id") Long id);
}

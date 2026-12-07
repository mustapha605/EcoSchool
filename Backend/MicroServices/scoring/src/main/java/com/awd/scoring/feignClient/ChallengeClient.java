package com.awd.scoring.feignClient;

import com.awd.scoring.dto.ChallengeDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Declarative REST client to MS2 (challenge).
 * No host and no port: "CHALLENGE-SERVICE" is the logical name registered in Eureka,
 * Eureka gives the list of UP instances and Spring Cloud LoadBalancer chooses one of them.
 */
@FeignClient(name = "CHALLENGE-SERVICE", fallbackFactory = ChallengeClientFallbackFactory.class)
public interface ChallengeClient {

    // Same path as ChallengeController of MS2 (@RequestMapping("/api") + @GetMapping("/challenges/{id}"))
    @GetMapping("/api/challenges/{id}")
    ChallengeDto findById(@PathVariable("id") Long id);
}

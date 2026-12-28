package com.awd.scoring.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI scoringOpenApi(@Value("${server.port:8084}") String port) {
        return new OpenAPI()
                .info(new Info()
                        .title("Scoring Microservice API (MS4)")
                        .version("1.0.0")
                        .description("REST API to manage the points, badges and leaderboards of EcoSchool. "
                                + "pupilId and classId belong to MS1 (school-class): MS4 only stores their ids. "
                                + "MS2 (challenge) and MS3 (quiz) record points with POST /api/scoring/score-entries; "
                                + "the badges reached by the pupil's new total are then awarded automatically. "
                                + "Errors are returned in Problem Details format (400, 404, 409)."))
                .servers(List.of(new Server().url("/").description("Current host (direct or through the gateway)")));    }
}

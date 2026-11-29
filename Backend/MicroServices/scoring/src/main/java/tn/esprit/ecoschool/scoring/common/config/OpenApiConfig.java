package tn.esprit.ecoschool.scoring.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger / OpenAPI configuration of MS4 scoring. */
@Configuration
public class OpenApiConfig {

    private static final String DESCRIPTION = """
            Scores, badges and leaderboards of the EcoSchool platform (MS4 scoring).

            **Who calls MS4.** MS2 (challenge) records points when a teacher validates a submission \
            (sourceType SUBMISSION). MS3 (quiz) records points when a pupil passes a quiz (sourceType QUIZ). \
            Pupils and teachers read scores, badges and leaderboards.

            **Automatic badges.** After each new score entry, every badge with requiredPoints > 0 that the \
            pupil's new total reaches is awarded automatically. Badges with requiredPoints = 0 are special \
            badges, awarded manually only.

            **Identifiers owned by MS1.** pupilId and classId belong to MS1 (school-class). In this version \
            MS4 does not check them against MS1: an unknown pupil or class simply has 0 points. \
            Known limitation: the check will be added when the services call each other \
            (OpenFeign + Eureka, microservices chapter).

            **Authentication.** Login (use case "S'authentifier") is handled by MS1. This version of MS4 \
            does not check any token yet: every route is public. Security will be added at platform level \
            in a later chapter.

            **Versioning.** The URIs have no version number (/api/...), the same convention as the JobBoard \
            API of the course. If a breaking change is ever needed, the new version will be exposed under \
            /api/v2/... while /api/... keeps working.

            **Errors.** Every error is returned in Problem Details format (RFC 9457, application/problem+json): \
            400 invalid input, 404 resource not found, 409 business rule violated.
            """;

    @Bean
    public OpenAPI scoringOpenApi() {
        return new OpenAPI().info(new Info()
                .title("MS4 scoring API")
                .version("1.0.0")
                .description(DESCRIPTION));
    }
}

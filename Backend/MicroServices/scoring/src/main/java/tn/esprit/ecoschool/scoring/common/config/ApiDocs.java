package tn.esprit.ecoschool.scoring.common.config;

/** Constants shared by the Swagger annotations of the controllers. */
public final class ApiDocs {

    /** Media type of error responses (RFC 9457). */
    public static final String PROBLEM_JSON = "application/problem+json";

    // ---- Examples of error responses shown in Swagger UI (Problem Details format) ----

    public static final String EX_400_BADGE = "{\"type\":\"about:blank\",\"title\":\"Bad Request\",\"status\":400,"
            + "\"detail\":\"code must not be blank; name must not be blank\",\"instance\":\"/api/badges\"}";

    public static final String EX_400_EMPTY_PATCH = "{\"type\":\"about:blank\",\"title\":\"Bad Request\",\"status\":400,"
            + "\"detail\":\"At least one field must be provided\",\"instance\":\"/api/badges/1\"}";

    public static final String EX_400_AWARD = "{\"type\":\"about:blank\",\"title\":\"Bad Request\",\"status\":400,"
            + "\"detail\":\"badgeId must not be null\",\"instance\":\"/api/pupils/3/badges\"}";

    public static final String EX_400_SCORE_ENTRY = "{\"type\":\"about:blank\",\"title\":\"Bad Request\",\"status\":400,"
            + "\"detail\":\"points must be greater than 0; pupilId must not be blank\",\"instance\":\"/api/score-entries\"}";

    public static final String EX_400_PAGINATION = "{\"type\":\"about:blank\",\"title\":\"Bad Request\",\"status\":400,"
            + "\"detail\":\"size must be between 1 and 100\",\"instance\":\"/api/score-entries\"}";

    public static final String EX_400_LIMIT = "{\"type\":\"about:blank\",\"title\":\"Bad Request\",\"status\":400,"
            + "\"detail\":\"limit must be between 1 and 100\",\"instance\":\"/api/leaderboard\"}";

    public static final String EX_404_BADGE = "{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,"
            + "\"detail\":\"Badge 999 not found\",\"instance\":\"/api/badges/999\"}";

    public static final String EX_404_PUPIL_BADGE = "{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,"
            + "\"detail\":\"Pupil 3 does not have badge 1\",\"instance\":\"/api/pupils/3/badges/1\"}";

    public static final String EX_404_SCORE_ENTRY = "{\"type\":\"about:blank\",\"title\":\"Not Found\",\"status\":404,"
            + "\"detail\":\"Score entry 999 not found\",\"instance\":\"/api/score-entries/999\"}";

    public static final String EX_409_BADGE_UNIQUE = "{\"type\":\"about:blank\",\"title\":\"Conflict\",\"status\":409,"
            + "\"detail\":\"A badge with code 'ECO_STARTER' already exists\",\"instance\":\"/api/badges\"}";

    public static final String EX_409_BADGE_AWARDED = "{\"type\":\"about:blank\",\"title\":\"Conflict\",\"status\":409,"
            + "\"detail\":\"Badge 1 has been awarded 4 time(s) and cannot be deleted\",\"instance\":\"/api/badges/1\"}";

    public static final String EX_409_ALREADY_AWARDED = "{\"type\":\"about:blank\",\"title\":\"Conflict\",\"status\":409,"
            + "\"detail\":\"Pupil 1 already has badge 1\",\"instance\":\"/api/pupils/1/badges\"}";

    public static final String EX_409_SOURCE = "{\"type\":\"about:blank\",\"title\":\"Conflict\",\"status\":409,"
            + "\"detail\":\"Points for QUIZ quiz-result-1 have already been recorded\",\"instance\":\"/api/score-entries\"}";

    private ApiDocs() {
    }
}

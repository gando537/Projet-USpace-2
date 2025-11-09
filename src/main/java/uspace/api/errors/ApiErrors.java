package uspace.api.errors;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Utilitaire centralisé pour construire des réponses d'erreur JSON
 * au format:
 * {
 *   "error": "Error message here",
 *   "description": "Detailed description here"
 * }
 */
public final class ApiErrors {

    private ApiErrors() {}

    public static Response badRequest(String code, String description) {
        return build(Response.Status.BAD_REQUEST, code, description);
    }

    public static Response notFound(String code, String description) {
        return build(Response.Status.NOT_FOUND, code, description);
    }

    public static Response missingParameter(String parameterName) {
        String code = "MISSING_PARAMETER";
        String description = "Missing parameter: " + parameterName;
        return badRequest(code, description);
    }

    public static Response invalidParameter(String parameterName) {
        String code = "INVALID_PARAMETER";
        return badRequest(code, parameterName);
    }

    private static Response build(Response.Status status, String code, String description) {
        var errorBody = new ErrorBody(code, description);
        return Response.status(status).type(MediaType.APPLICATION_JSON_TYPE)
                .entity(errorBody).build();
    }

    private static class ErrorBody {
        public String error;
        public String description;

        public ErrorBody() {}

        public ErrorBody(String error, String description) {
            this.error = error;
            this.description = description;
        }
    }
}

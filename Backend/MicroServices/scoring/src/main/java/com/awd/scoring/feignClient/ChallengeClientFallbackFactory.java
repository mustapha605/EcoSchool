package com.awd.scoring.feignClient;

import com.awd.scoring.exception.ServiceUnavailableException;
import feign.FeignException;
import feign.codec.DecodeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * Called by the circuit breaker when a call to CHALLENGE-SERVICE fails
 * (MS2 stopped, missing from Eureka, timeout, 5xx) or when the circuit is OPEN.
 * The fallback must not hide a real answer of MS2: a 404 (unknown challenge) is thrown again
 * so that the client still gets a 404, every other failure becomes a clear 503.
 */
@Component
public class ChallengeClientFallbackFactory implements FallbackFactory<ChallengeClient> {

    private static final Logger log = LoggerFactory.getLogger(ChallengeClientFallbackFactory.class);

    @Override
    public ChallengeClient create(Throwable cause) {
        return id -> {
            FeignException.NotFound notFound = findCause(cause, FeignException.NotFound.class);
            if (notFound != null) {
                // MS2 answered "this challenge does not exist": keep the 404
                throw notFound;
            }
            DecodeException decodeError = findCause(cause, DecodeException.class);
            if (decodeError != null) {
                // MS2 answered, but with a body MS4 cannot read: keep the 502
                throw decodeError;
            }
            log.warn("CHALLENGE-SERVICE call failed for challenge {} ({}), fallback returns 503",
                    id, cause.toString());
            throw new ServiceUnavailableException("CHALLENGE-SERVICE unavailable, try again later");
        };
    }

    /** The circuit breaker may wrap the Feign exception (ExecutionException...): look in the whole cause chain. */
    private static <T extends Throwable> T findCause(Throwable error, Class<T> type) {
        Throwable current = error;
        while (current != null) {
            if (type.isInstance(current)) {
                return type.cast(current);
            }
            current = current.getCause() == current ? null : current.getCause();
        }
        return null;
    }
}

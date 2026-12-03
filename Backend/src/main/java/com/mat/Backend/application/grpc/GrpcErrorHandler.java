package com.mat.Backend.application.grpc;

import com.mat.Backend.application.exception.BadRequestException;
import com.mat.Backend.application.exception.ConflictException;
import com.mat.Backend.application.exception.ResourceNotFoundException;
import io.grpc.Status;
import io.grpc.StatusException;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.grpc.server.exception.GrpcExceptionHandler;
import org.springframework.stereotype.Component;

/**
 * Turns the service layer's exceptions into gRPC status codes, the same way the REST handler
 * turns them into HTTP statuses.
 */
@Component
public class GrpcErrorHandler implements GrpcExceptionHandler {
    /**
     * @param exception thrown by a gRPC service method
     * @return the status sent to the client, or null to let Spring use its default (UNKNOWN)
     */
    @Override
    public @Nullable StatusException handleException(Throwable exception) {
        if (exception instanceof ResourceNotFoundException) {
            return Status.NOT_FOUND.withDescription(exception.getMessage()).asException();
        }
        if (exception instanceof BadRequestException) {
            return Status.INVALID_ARGUMENT.withDescription(exception.getMessage()).asException();
        }
        if (exception instanceof ConflictException) {
            return Status.ALREADY_EXISTS.withDescription(exception.getMessage()).asException();
        }
        if (exception instanceof DataIntegrityViolationException) {
            return Status.FAILED_PRECONDITION.withDescription("Request conflicts with existing data").asException();
        }
        return null;
    }
}

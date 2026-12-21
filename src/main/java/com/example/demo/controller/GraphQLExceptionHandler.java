package com.example.demo.controller;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.Objects;

@Component
public class GraphQLExceptionHandler extends DataFetcherExceptionResolverAdapter {
    @Override
    protected GraphQLError resolveToSingleError(Throwable exception, DataFetchingEnvironment environment) {
        ErrorType errorType = switch (exception) {
            case NoSuchElementException ignored -> ErrorType.NOT_FOUND;
            case IllegalArgumentException ignored -> ErrorType.BAD_REQUEST;
            case DateTimeParseException ignored -> ErrorType.BAD_REQUEST;
            default -> ErrorType.INTERNAL_ERROR;
        };
        return GraphqlErrorBuilder.newError(environment)
                .message(Objects.toString(exception.getMessage(), errorType.name()))
                .errorType(errorType)
                .build();
    }
}

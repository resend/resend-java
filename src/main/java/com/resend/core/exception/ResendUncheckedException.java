package com.resend.core.exception;

/**
 * Unchecked wrapper for a {@link ResendException}, thrown where a checked exception cannot be,
 * such as while iterating the results of a {@code listAll} call.
 */
public class ResendUncheckedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Wraps the given {@link ResendException}.
     *
     * @param cause The underlying Resend exception.
     */
    public ResendUncheckedException(ResendException cause) {
        super(cause.getMessage(), cause);
    }

    /**
     * Returns the underlying {@link ResendException}.
     *
     * @return The wrapped Resend exception.
     */
    @Override
    public synchronized ResendException getCause() {
        return (ResendException) super.getCause();
    }
}

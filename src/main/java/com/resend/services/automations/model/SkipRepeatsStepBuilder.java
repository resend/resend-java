package com.resend.services.automations.model;

/**
 * Builder for creating skip_repeats automation steps.
 *
 * <p>A skip_repeats step lets each contact through only once. A run that reaches
 * the step for a contact that already went through it ends with status {@code skipped}.
 * Configure it with exactly one of {@link #always()} or {@link #forDuration(String)}.</p>
 */
public class SkipRepeatsStepBuilder extends AbstractStepBuilder<SkipRepeatsStepBuilder> {

    /**
     * Constructs a SkipRepeatsStepBuilder with the specified key.
     *
     * @param key The step key.
     */
    public SkipRepeatsStepBuilder(String key) {
        super(key);
    }

    @Override
    protected StepType getType() {
        return StepType.SKIP_REPEATS;
    }

    /**
     * Lets the contact through once. The block lasts until the contact stops
     * reaching the step for 180 days (each blocked arrival renews it).
     *
     * @return The builder instance.
     */
    public SkipRepeatsStepBuilder always() {
        config.remove("duration");
        return addConfig("skip", "always");
    }

    /**
     * Lets the contact through once per time window.
     *
     * @param duration The window as a human-readable duration (e.g., "1 hour", "7 days", "4 weeks").
     *                 Must be between 1 hour and 90 days.
     * @return The builder instance.
     * @throws IllegalArgumentException if {@code duration} is null or blank.
     */
    public SkipRepeatsStepBuilder forDuration(String duration) {
        if (isBlank(duration)) {
            throw new IllegalArgumentException("duration must not be null or blank");
        }
        addConfig("skip", "for");
        return addConfig("duration", duration);
    }

    /**
     * Builds a new skip_repeats AutomationStep.
     *
     * @return A new AutomationStep.
     * @throws IllegalArgumentException if neither {@link #always()} nor {@link #forDuration(String)} was called.
     */
    @Override
    public AutomationStep build() {
        if (!config.containsKey("skip")) {
            throw new IllegalArgumentException("skip must be set by calling always() or forDuration(duration)");
        }
        return super.build();
    }

    private static boolean isBlank(String value) {
        if (value == null) {
            return true;
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (!Character.isWhitespace(c) && !Character.isSpaceChar(c)) {
                return false;
            }
        }
        return true;
    }
}

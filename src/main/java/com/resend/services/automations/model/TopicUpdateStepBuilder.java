package com.resend.services.automations.model;

/**
 * Builder for creating topic_update automation steps.
 *
 * <p>A topic_update step sets the contact's subscription to one topic.
 * The config is exactly {@code topic_id} and {@code subscription}
 * ({@code opt_in} or {@code opt_out}).</p>
 */
public class TopicUpdateStepBuilder extends AbstractStepBuilder<TopicUpdateStepBuilder> {

    /**
     * Constructs a TopicUpdateStepBuilder with the specified key.
     *
     * @param key The step key.
     */
    public TopicUpdateStepBuilder(String key) {
        super(key);
    }

    @Override
    protected StepType getType() {
        return StepType.TOPIC_UPDATE;
    }

    /**
     * Sets the topic ID. One topic per step.
     *
     * @param topicId The topic ID.
     * @return The builder instance.
     * @throws IllegalArgumentException if {@code topicId} is null or blank.
     */
    public TopicUpdateStepBuilder topicId(String topicId) {
        if (isBlank(topicId)) {
            throw new IllegalArgumentException("topicId must not be null or blank");
        }
        return addConfig("topic_id", topicId);
    }

    /**
     * Sets the subscription for the topic.
     *
     * @param subscription The subscription action ({@code "opt_in"} or {@code "opt_out"}).
     * @return The builder instance.
     * @throws IllegalArgumentException if {@code subscription} is not {@code opt_in} or {@code opt_out}.
     */
    public TopicUpdateStepBuilder subscription(String subscription) {
        if (!"opt_in".equals(subscription) && !"opt_out".equals(subscription)) {
            throw new IllegalArgumentException("subscription must be opt_in or opt_out");
        }
        return addConfig("subscription", subscription);
    }

    /**
     * Builds a new topic_update AutomationStep.
     *
     * @return A new AutomationStep.
     * @throws IllegalArgumentException if {@link #topicId(String)} or {@link #subscription(String)} was not called.
     */
    @Override
    public AutomationStep build() {
        if (!config.containsKey("topic_id") || !config.containsKey("subscription")) {
            throw new IllegalArgumentException("topicId and subscription must be set");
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

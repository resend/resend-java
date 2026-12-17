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
     */
    public TopicUpdateStepBuilder topicId(String topicId) {
        return addConfig("topic_id", topicId);
    }

    /**
     * Sets the subscription for the topic.
     *
     * @param subscription The subscription action ({@code "opt_in"} or {@code "opt_out"}).
     * @return The builder instance.
     */
    public TopicUpdateStepBuilder subscription(String subscription) {
        return addConfig("subscription", subscription);
    }
}

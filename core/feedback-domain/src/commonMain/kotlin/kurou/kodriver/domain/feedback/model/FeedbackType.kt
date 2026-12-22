package kurou.kodriver.domain.feedback.model

public enum class FeedbackType(
    public val tagValue: String,
) {
    BugReport("bug_report"),
    FeatureRequest("feature_request"),
    Question("question"),
    Other("other"),
}

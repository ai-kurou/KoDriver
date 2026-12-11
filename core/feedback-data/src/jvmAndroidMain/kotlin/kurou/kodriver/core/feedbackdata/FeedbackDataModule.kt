package kurou.kodriver.core.feedbackdata

import kurou.kodriver.domain.feedback.repository.FeedbackSenderRepository
import org.koin.core.module.Module
import org.koin.dsl.module

/** フィードバック送信（Sentry User Feedback）の Repository を登録する Koin モジュール。 */
public val feedbackDataModule: Module =
    module {
        single<FeedbackSenderRepository> { SentryFeedbackSenderRepository() }
    }

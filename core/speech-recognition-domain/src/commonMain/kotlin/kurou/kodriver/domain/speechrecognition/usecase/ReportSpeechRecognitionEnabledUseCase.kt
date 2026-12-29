package kurou.kodriver.domain.speechrecognition.usecase

import kurou.kodriver.domain.speechrecognition.repository.SpeechRecognitionStateRepository

public class ReportSpeechRecognitionEnabledUseCase(
    private val repository: SpeechRecognitionStateRepository,
) {
    public operator fun invoke(enabled: Boolean): Unit = repository.update(enabled)
}

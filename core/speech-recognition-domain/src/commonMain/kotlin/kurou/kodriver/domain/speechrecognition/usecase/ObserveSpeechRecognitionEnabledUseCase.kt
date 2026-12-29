package kurou.kodriver.domain.speechrecognition.usecase

import kotlinx.coroutines.flow.StateFlow
import kurou.kodriver.domain.speechrecognition.repository.SpeechRecognitionStateRepository

public class ObserveSpeechRecognitionEnabledUseCase(
    private val repository: SpeechRecognitionStateRepository,
) {
    public operator fun invoke(): StateFlow<Boolean> = repository.enabled
}

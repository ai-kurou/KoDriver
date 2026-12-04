package kurou.kodriver.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/**
 * タブの再選択・スクロール要求のカウンターをまとめた状態ホルダー。
 * 各タブの内容は、カウンターの値が変わったことを検知して先頭へのスクロールなどを行う。
 */
@Stable
internal class AppTabRequests(
    manualReadoutTabReselect: Int = 0,
    autoReadoutListScrollToTop: Int = 0,
    otherListScrollToTop: Int = 0,
    speechRecognitionScrollToTop: Int = 0,
) {
    var manualReadoutTabReselect by mutableIntStateOf(manualReadoutTabReselect)
        private set
    var autoReadoutListScrollToTop by mutableIntStateOf(autoReadoutListScrollToTop)
        private set
    var otherListScrollToTop by mutableIntStateOf(otherListScrollToTop)
        private set
    var speechRecognitionScrollToTop by mutableIntStateOf(speechRecognitionScrollToTop)
        private set

    fun requestManualReadoutTabReselect() {
        manualReadoutTabReselect++
    }

    fun requestAutoReadoutScrollToTop() {
        autoReadoutListScrollToTop++
    }

    fun requestOtherListScrollToTop() {
        otherListScrollToTop++
    }

    fun requestSpeechRecognitionScrollToTop() {
        speechRecognitionScrollToTop++
    }

    companion object {
        val Saver: Saver<AppTabRequests, Any> =
            listSaver(
                save = {
                    listOf(
                        it.manualReadoutTabReselect,
                        it.autoReadoutListScrollToTop,
                        it.otherListScrollToTop,
                        it.speechRecognitionScrollToTop,
                    )
                },
                restore = { AppTabRequests(it[0], it[1], it[2], it[3]) },
            )
    }
}

@Composable
internal fun rememberAppTabRequests(): AppTabRequests =
    rememberSaveable(saver = AppTabRequests.Saver) {
        AppTabRequests()
    }

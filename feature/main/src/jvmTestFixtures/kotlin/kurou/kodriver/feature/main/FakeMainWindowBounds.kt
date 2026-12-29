package kurou.kodriver.feature.main

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kurou.kodriver.domain.model.MainWindowBounds
import kurou.kodriver.domain.repository.MainWindowBoundsPreferencesRepository
import kurou.kodriver.domain.usecase.ObserveMainWindowBoundsUseCase
import kurou.kodriver.domain.usecase.SaveMainWindowBoundsUseCase
import org.koin.dsl.module

/**
 * メインウィンドウの位置・サイズの Fake（testFixtures）。`:core:domain` を参照できない `app:shared` の
 * テストから使えるように、値は `x`、`y`、`width`、`height` の順の `Int` だけで受け渡しする。
 */
class FakeMainWindowBounds(
    x: Int,
    y: Int,
    width: Int,
    height: Int,
) {
    private val state = MutableStateFlow(MainWindowBounds(x = x, y = y, width = width, height = height))

    /** 現在の保存値を `x`、`y`、`width`、`height` の順で返す。 */
    val saved: List<Int>
        get() = with(state.value) { listOf(x, y, width, height) }

    private val repository =
        object : MainWindowBoundsPreferencesRepository {
            override fun observeMainWindowBounds(): Flow<MainWindowBounds> = state

            override suspend fun saveMainWindowBounds(bounds: MainWindowBounds) {
                state.value = bounds
            }
        }

    val module =
        module {
            factory { ObserveMainWindowBoundsUseCase(repository) }
            factory { SaveMainWindowBoundsUseCase(repository) }
        }
}

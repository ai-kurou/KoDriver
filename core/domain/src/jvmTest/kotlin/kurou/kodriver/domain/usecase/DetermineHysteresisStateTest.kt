package kurou.kodriver.domain.usecase

import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineHysteresisStateTest {
    @Test
    fun `高温閾値に達すると有効になり 冷却閾値以下になると無効になる`() {
        val cases =
            listOf(
                Triple("いずれかの値が高温閾値に達する", listOf(89f, 90f) to false, true),
                Triple("すべての値が冷却閾値以下になる", listOf(84f, 85f) to true, false),
            )

        cases.forEach { (name, valuesAndState, expected) ->
            val (values, currentState) = valuesAndState
            assertEquals(
                expected,
                determineHysteresisState(
                    valuesCelsius = values,
                    highThresholdCelsius = 90f,
                    hysteresisCelsius = 5f,
                    currentState = currentState,
                ),
                name,
            )
        }
    }

    @Test
    fun `ヒステリシス範囲内では現在の状態を保つ`() {
        listOf(true, false).forEach { currentState ->
            assertEquals(
                currentState,
                determineHysteresisState(
                    valuesCelsius = listOf(87f),
                    highThresholdCelsius = 90f,
                    hysteresisCelsius = 5f,
                    currentState = currentState,
                ),
                "currentState=$currentState",
            )
        }
    }

    @Test
    fun `値が空の場合は現在の状態を保つ`() {
        listOf(true, false).forEach { currentState ->
            assertEquals(
                currentState,
                determineHysteresisState(
                    valuesCelsius = emptyList(),
                    highThresholdCelsius = 90f,
                    hysteresisCelsius = 5f,
                    currentState = currentState,
                ),
            )
        }
    }
}

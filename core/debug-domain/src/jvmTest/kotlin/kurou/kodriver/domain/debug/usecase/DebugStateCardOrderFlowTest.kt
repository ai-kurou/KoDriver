package kurou.kodriver.domain.debug.usecase

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@OptIn(ExperimentalCoroutinesApi::class)
class DebugStateCardOrderFlowTest {
    private enum class TestKey { A, B, C }

    private val defaultOrder = listOf(TestKey.A, TestKey.B, TestKey.C)

    @Test
    fun `初期保存順を維持して不足カードを既定順で補完する`() =
        runTest {
            val persisted = listOf(TestKey.C, TestKey.B)
            val flow =
                DebugStateCardOrderFlow(
                    persistedOrder = flowOf(persisted),
                    defaultOrder = defaultOrder,
                    resolveCardOrder = ResolveDebugStateCardOrderUseCase(),
                )

            assertEquals(persisted + defaultOrder.filter { it !in persisted }, flow.order.first())
        }

    @Test
    fun `保存順が空なら既定順へフォールバックする`() =
        runTest {
            val flow =
                DebugStateCardOrderFlow(
                    persistedOrder = flowOf(emptyList()),
                    defaultOrder = defaultOrder,
                    resolveCardOrder = ResolveDebugStateCardOrderUseCase(),
                )

            assertEquals(defaultOrder, flow.order.first())
        }

    @Test
    fun `並べ替え結果は保存値が追いつくまで表示し追いついた後は保存値に従う`() =
        runTest {
            val persisted = MutableStateFlow(defaultOrder)
            val flow = createFlow(persisted)
            val orders = mutableListOf<List<TestKey>>()
            backgroundScope.launch { flow.order.collect { orders.add(it) } }
            testScheduler.runCurrent()

            val dragged = listOf(TestKey.B, TestKey.A, TestKey.C)
            val save = flow.reorder(dragged) {}
            testScheduler.runCurrent()
            assertEquals(dragged, orders.last())

            save()
            testScheduler.runCurrent()
            assertEquals(dragged, orders.last())

            persisted.update { dragged }
            testScheduler.runCurrent()
            persisted.update { defaultOrder.reversed() }
            testScheduler.runCurrent()
            assertEquals(defaultOrder.reversed(), orders.last())
        }

    @Test
    fun `保存に失敗した場合は保存値の表示に戻す`() =
        runTest {
            val flow = createFlow(MutableStateFlow(defaultOrder))
            val orders = mutableListOf<List<TestKey>>()
            backgroundScope.launch { flow.order.collect { orders.add(it) } }
            val save = flow.reorder(defaultOrder.reversed()) { error("save failed") }
            testScheduler.runCurrent()
            assertEquals(defaultOrder.reversed(), orders.last())

            assertFailsWith<IllegalStateException> { save() }
            testScheduler.runCurrent()
            assertEquals(defaultOrder, orders.last())
        }

    @Test
    fun `先の保存が完了しても後の並べ替え結果を表示し続ける`() =
        runTest {
            val flow = createFlow(MutableStateFlow(defaultOrder))
            val first = flow.reorder(defaultOrder.reversed()) {}
            val dragged = listOf(TestKey.B, TestKey.A, TestKey.C)
            flow.reorder(dragged) {}

            first()

            assertEquals(dragged, flow.order.first())
        }

    private fun createFlow(persistedOrder: Flow<List<TestKey>>) =
        DebugStateCardOrderFlow(
            persistedOrder = persistedOrder,
            defaultOrder = defaultOrder,
            resolveCardOrder = ResolveDebugStateCardOrderUseCase(),
        )

    @Test
    fun `全件並べ替え済みの保存順をそのまま返す`() =
        runTest {
            val reversed = defaultOrder.reversed()
            val flow =
                DebugStateCardOrderFlow(
                    persistedOrder = flowOf(reversed),
                    defaultOrder = defaultOrder,
                    resolveCardOrder = ResolveDebugStateCardOrderUseCase(),
                )

            assertEquals(reversed, flow.order.first())
        }
}

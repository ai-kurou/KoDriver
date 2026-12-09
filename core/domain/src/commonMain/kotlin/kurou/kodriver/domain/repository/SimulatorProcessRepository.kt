package kurou.kodriver.domain.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.model.Simulator

/**
 * シミュレーターのプロセスの起動を検出するRepository。
 * 実際にプロセスを監視できるのはWindows（Desktop）版のみ。
 */
public interface SimulatorProcessRepository {
    /**
     * 「未起動から起動」に変わったシミュレーターを、起動を検出するたびに流す。
     * 購読開始時点で既に起動中のシミュレーターは流さない。
     * 同じシミュレーターは、いったん終了して再度起動したときだけ再び流す。
     * 複数が同時に起動した場合は [Simulator.entries] の順に流す。
     */
    public fun observeLaunchedSimulators(): Flow<Simulator>
}

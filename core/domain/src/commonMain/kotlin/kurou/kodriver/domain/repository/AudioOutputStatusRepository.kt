package kurou.kodriver.domain.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.model.SilentOutputCause

/** 音量が十分でも読み上げが聞こえなくなる端末側の状態を監視するRepository。検出できないプラットフォームは常にnullを流す。 */
public interface AudioOutputStatusRepository {
    /** 無音の原因を流す。無音でなければnull。 */
    public fun observeSilentCause(): Flow<SilentOutputCause?>
}

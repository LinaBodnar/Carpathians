package com.bodnar.carpathians.data.peaks

import com.bodnar.carpathians.domain.auth.AuthError
import com.bodnar.carpathians.domain.auth.AuthResult
import com.bodnar.carpathians.domain.peaks.PeaksPage
import com.bodnar.carpathians.domain.peaks.PeaksRepository
import com.bodnar.carpathians.logging.AppLogger
import kotlinx.coroutines.CancellationException

class PeaksRepositoryImpl(
    private val dataSource: PeaksDataSource,
) : PeaksRepository {

    private val log = AppLogger.withTag("PeaksRepository")

    override suspend fun getPeaks(limit: Int, offset: Int): AuthResult<PeaksPage> = try {
        val page = dataSource.page(limit = limit, offset = offset)
        log.i { "Loaded ${page.items.size} peaks at offset $offset of ${page.total}" }
        AuthResult.Success(page)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        log.w(e) { "Peaks request failed" }
        AuthResult.Failure(AuthError.Unknown)
    }
}

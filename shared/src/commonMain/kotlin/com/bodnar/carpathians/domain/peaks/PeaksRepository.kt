package com.bodnar.carpathians.domain.peaks

import com.bodnar.carpathians.domain.auth.AuthResult

interface PeaksRepository {
    suspend fun getPeaks(limit: Int, offset: Int): AuthResult<PeaksPage>
}

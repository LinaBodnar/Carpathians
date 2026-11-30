package com.bodnar.carpathians.domain.peaks

import com.bodnar.carpathians.domain.auth.AuthResult

class GetPeaksPageUseCase(private val repository: PeaksRepository) {
    suspend operator fun invoke(limit: Int, offset: Int): AuthResult<PeaksPage> =
        repository.getPeaks(limit = limit, offset = offset)
}

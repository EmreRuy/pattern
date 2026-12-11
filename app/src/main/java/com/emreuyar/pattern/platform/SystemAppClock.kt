package com.emreuyar.pattern.platform

import android.os.SystemClock
import com.emreuyar.pattern.domain.time.AppClock
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SystemAppClock @Inject constructor() : AppClock {
    override fun instant(): Instant = Instant.now()
    override fun zone(): ZoneId = ZoneId.systemDefault()
    override fun elapsedRealtimeMs(): Long = SystemClock.elapsedRealtime()
}

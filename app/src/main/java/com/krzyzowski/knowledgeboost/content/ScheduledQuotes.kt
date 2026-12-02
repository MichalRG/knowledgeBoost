package com.krzyzowski.knowledgeboost.content

import java.time.LocalDate
import java.time.MonthDay

class ScheduledQuotes(private val byDay: Map<MonthDay, DailyQuote> = emptyMap()) {
    fun on(day: LocalDate): DailyQuote? = byDay[MonthDay.from(day)]
}

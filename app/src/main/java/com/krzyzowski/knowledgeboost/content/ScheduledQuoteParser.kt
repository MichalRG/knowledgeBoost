package com.krzyzowski.knowledgeboost.content

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.MonthDay
import java.time.format.DateTimeParseException

class ScheduledQuoteParser {
    fun parse(text: String): ScheduledQuotes {
        val json = try {
            JSONObject(text)
        } catch (error: JSONException) {
            throw IllegalArgumentException("$FILE_NAME: not a valid JSON object (${error.message})", error)
        }
        val quotes = json.opt("quotes")
        require(quotes is JSONArray) { "$FILE_NAME: quotes must be an array" }
        val entries = List(quotes.length()) { index ->
            val where = "$FILE_NAME quote ${index + 1}"
            val entry = quotes.opt(index)
            require(entry is JSONObject) { "$where: must be an object" }
            val day = try {
                MonthDay.parse("--${entry.requiredString(where, "day")}")
            } catch (error: DateTimeParseException) {
                throw IllegalArgumentException("$where: day must look like MM-dd (${error.message})", error)
            }
            day to DailyQuoteJson.decode(entry, where)
        }
        require(entries.map { it.first }.distinct().size == entries.size) { "$FILE_NAME: duplicate days" }
        return ScheduledQuotes(entries.toMap())
    }

    companion object {
        const val FILE_NAME = "scheduled-quotes.json"
    }
}

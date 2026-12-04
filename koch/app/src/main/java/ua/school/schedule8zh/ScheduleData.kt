package ua.school.schedule8zh

import java.util.Calendar

data class Lesson(
    val num: String,
    val subject: String,
    val room: String,
    val startMin: Int,
    val endMin: Int,
    val icon: String
) {
    fun timeRange(): String = "${formatMin(startMin)} – ${formatMin(endMin)}"
    fun startFormatted(): String = formatMin(startMin)

    companion object {
        fun formatMin(totalMinutes: Int): String {
            val h = totalMinutes / 60
            val m = totalMinutes % 60
            return String.format("%d:%02d", h, m)
        }
    }
}

data class WidgetState(
    val statusLabel: String,
    val mainLesson: Lesson,
    val subtitle: String,
    val nextLessons: List<Lesson>,
    val totalLessons: Int,
    val activeIndex: Int
)

object ScheduleData {

    private val regularBells = mapOf(
        "1" to Pair(8 * 60 + 0, 8 * 60 + 40),
        "2" to Pair(8 * 60 + 45, 9 * 60 + 25),
        "3" to Pair(9 * 60 + 35, 10 * 60 + 15),
        "4" to Pair(10 * 60 + 30, 11 * 60 + 10),
        "5" to Pair(11 * 60 + 25, 12 * 60 + 5),
        "6" to Pair(12 * 60 + 15, 12 * 60 + 55),
        "7" to Pair(13 * 60 + 0, 13 * 60 + 40)
    )

    private val fridayBells = mapOf(
        "Год. сп." to Pair(8 * 60 + 0, 8 * 60 + 30),
        "1" to Pair(8 * 60 + 35, 9 * 60 + 15),
        "2" to Pair(9 * 60 + 20, 10 * 60 + 0),
        "3" to Pair(10 * 60 + 10, 10 * 60 + 50),
        "4" to Pair(11 * 60 + 0, 11 * 60 + 40),
        "5" to Pair(11 * 60 + 45, 12 * 60 + 25),
        "6" to Pair(12 * 60 + 30, 13 * 60 + 10),
        "7" to Pair(13 * 60 + 15, 13 * 60 + 55)
    )

    private fun iconFor(subject: String): String = when {
        subject.contains("Українська", true) -> "📘"
        subject.contains("Зарубіжна", true) -> "📚"
        subject.contains("Математика", true) -> "➗"
        subject.contains("Музика", true) -> "🎵"
        subject.contains("Історія", true) -> "🏛️"
        subject.contains("Фізична", true) || subject.contains("Фізкультура", true) -> "⚽"
        subject.contains("Англійська", true) -> "🇬🇧"
        subject.contains("Німецька", true) -> "🇩🇪"
        subject.contains("Інформатика", true) -> "💻"
        subject.contains("Технології", true) -> "🛠️"
        subject.contains("Географія", true) -> "🌍"
        subject.contains("Біологія", true) -> "🧬"
        subject.contains("Хімія", true) -> "🧪"
        subject.contains("Фізика", true) -> "⚛️"
        subject.contains("ЗБД", true) -> "🛡️"
        subject.contains("спілкування", true) -> "💬"
        else -> "📖"
    }

    private fun buildDay(dayOfWeek: Int): List<Lesson> {
        val raw = when (dayOfWeek) {
            Calendar.MONDAY -> listOf(
                Triple("1", "Українська л-ра", "14"),
                Triple("2", "Математика", "14"),
                Triple("3", "Музика", "14"),
                Triple("4", "Історія", "14"),
                Triple("5", "Фізична культура", "с/з"),
                Triple("6", "Англійська мова", "14 / 40"),
                Triple("7", "Інформатика", "1 / 16")
            )
            Calendar.TUESDAY -> listOf(
                Triple("1", "Німецька мова", "14"),
                Triple("2", "Технології", "6 / 8"),
                Triple("3", "Фізична культура", "с/з"),
                Triple("4", "Українська мова", "5 / 48"),
                Triple("5", "Математика", "5"),
                Triple("6", "Географія", "14")
            )
            Calendar.WEDNESDAY -> listOf(
                Triple("1", "Біологія", "14"),
                Triple("2", "Українська л-ра", "14"),
                Triple("3", "Історія", "14"),
                Triple("4", "Фізкультура", "с/з"),
                Triple("5", "Хімія", "41"),
                Triple("6", "Хімія", "41"),
                Triple("7", "Англійська мова", "14 / 34")
            )
            Calendar.THURSDAY -> listOf(
                Triple("1", "Німецька мова", "14 / 42"),
                Triple("2", "Фізика", "19"),
                Triple("3", "Фізика", "19"),
                Triple("4", "Англійська мова", "14 / 40"),
                Triple("5", "Українська мова", "14 / 6"),
                Triple("6", "Математика", "14")
            )
            Calendar.FRIDAY -> listOf(
                Triple("Год. сп.", "Год. спілкування", "14"),
                Triple("1", "Математика", "14"),
                Triple("2", "ЗБД", "5"),
                Triple("3", "Зарубіжна л-ра", "46"),
                Triple("4", "Українська мова", "14 / 5"),
                Triple("5", "Географія", "14"),
                Triple("6", "Біологія", "14"),
                Triple("7", "Інформатика", "1 / 16")
            )
            else -> emptyList()
        }
        val bells = if (dayOfWeek == Calendar.FRIDAY) fridayBells else regularBells
        return raw.mapNotNull { (num, subj, room) ->
            val time = bells[num] ?: return@mapNotNull null
            Lesson(num, subj, room, time.first, time.second, iconFor(subj))
        }
    }

    fun getCurrentState(now: Calendar = Calendar.getInstance()): WidgetState {
        val dow = now.get(Calendar.DAY_OF_WEEK)
        val curMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        val todayLessons = buildDay(dow)
        if (todayLessons.isNotEmpty()) {
            for (i in todayLessons.indices) {
                val lesson = todayLessons[i]
                if (curMin < lesson.startMin) {
                    val diff = lesson.startMin - curMin
                    val sub = if (i == 0 && diff > 60) "Сьогодні" else "Через $diff хв"
                    return WidgetState(
                        statusLabel = "НАСТУПНИЙ УРОК",
                        mainLesson = lesson,
                        subtitle = sub,
                        nextLessons = todayLessons.drop(i + 1).take(3),
                        totalLessons = todayLessons.size,
                        activeIndex = i
                    )
                }
                if (curMin in lesson.startMin until lesson.endMin) {
                    val left = lesson.endMin - curMin
                    return WidgetState(
                        statusLabel = "ЗАРАЗ ЙДЕ УРОК",
                        mainLesson = lesson,
                        subtitle = "До дзвінка $left хв",
                        nextLessons = todayLessons.drop(i + 1).take(3),
                        totalLessons = todayLessons.size,
                        activeIndex = i
                    )
                }
            }
        }

        // Otherwise show next school day
        val nextDow = when (dow) {
            Calendar.MONDAY -> Calendar.TUESDAY
            Calendar.TUESDAY -> Calendar.WEDNESDAY
            Calendar.WEDNESDAY -> Calendar.THURSDAY
            Calendar.THURSDAY -> Calendar.FRIDAY
            else -> Calendar.MONDAY
        }
        val nextLabel = when (dow) {
            Calendar.FRIDAY, Calendar.SATURDAY -> "У понеділок"
            else -> "Завтра"
        }
        val nextDayLessons = buildDay(nextDow)
        return WidgetState(
            statusLabel = "НАСТУПНИЙ УРОК",
            mainLesson = nextDayLessons.first(),
            subtitle = nextLabel,
            nextLessons = nextDayLessons.drop(1).take(3),
            totalLessons = nextDayLessons.size,
            activeIndex = 0
        )
    }
}

import java.text.SimpleDateFormat
import java.util.*

class DateUtils {
    companion object {
        enum class DateFormatMode(val format: String) {
            FORMAT_1("dd-MM-yyyy"),  // Example: 02-0-3-2024
            FORMAT_2("yyyy-MM-dd")    // Example: 2024-03-02
        }

        fun getCurrentDate(mode: DateFormatMode): String {
            val currentDate = Date()
            val dateFormatter = SimpleDateFormat(mode.format, Locale.getDefault())
            return dateFormatter.format(currentDate)
        }
    }
}

import android.util.Log
import java.text.SimpleDateFormat
import java.util.*

class DateUtils {
    companion object {
        val TAG: String = "DateUtils"
        enum class DateFormatMode(val format: String) {
            FORMAT_1("dd-MM-yyyy"),  // Example: 02-03-2024
            FORMAT_2("yyyy-MM-dd"),    // Example: 2024-03-02
            FORMAT_3("ddMMyyyy")    // Example: 02032024
        }

        fun getCurrentDate(mode: DateFormatMode): String {
            val currentDate = Date()
            val dateFormatter = SimpleDateFormat(mode.format, Locale.getDefault())
            return dateFormatter.format(currentDate)
        }

        fun convertDateFormat(dateStr: String, fromFormat: DateFormatMode): String? {
            val toFormat = if (fromFormat == DateFormatMode.FORMAT_1) DateFormatMode.FORMAT_2 else DateFormatMode.FORMAT_1

            return try {
                val parser = SimpleDateFormat(fromFormat.format, Locale.getDefault())
                val formatter = SimpleDateFormat(toFormat.format, Locale.getDefault())
                val date = parser.parse(dateStr)
                date?.let { formatter.format(it) }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

        fun extractDateFromDateTime(dateTimeStr: String): String? {
            return try {
                // Input format contains date + time
                val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                val date = inputFormat.parse(dateTimeStr)

                // Output format contains only date
                val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                date?.let { outputFormat.format(it) }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

        fun isSameDate(receivedDate: String?, currentDate: String): Boolean {
            return try {
                Log.e(TAG,"00022200000311  receivedDate    "+receivedDate+" \n "+currentDate)
                val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

                // Extract only date (ignore time if exists)
                val cleanReceived = receivedDate!!.substring(0, 10)

                val parsedReceived = formatter.parse(cleanReceived)
                val parsedCurrent = formatter.parse(currentDate)

                val recv = Calendar.getInstance().apply { time = parsedReceived!! }
                val curr = Calendar.getInstance().apply { time = parsedCurrent!! }

                recv.get(Calendar.YEAR) == curr.get(Calendar.YEAR) &&
                        recv.get(Calendar.MONTH) == curr.get(Calendar.MONTH) &&
                        recv.get(Calendar.DAY_OF_MONTH) == curr.get(Calendar.DAY_OF_MONTH)

            } catch (_: Exception) {
                false
            }
        }


    }


}

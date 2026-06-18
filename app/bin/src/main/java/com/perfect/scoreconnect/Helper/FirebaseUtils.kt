import android.content.Context
import org.json.JSONObject

object FirebaseUtils {
    fun getApiKey(context: Context): String? {
        var apiKey: String? = null
        try {
            // Read the JSON file from assets
            val `is` = context.assets.open("service-account.json")
            val size = `is`.available()
            val buffer = ByteArray(size)
            `is`.read(buffer)
            `is`.close()

            // Convert byte[] to String
            val json = String(buffer, charset("UTF-8"))

            // Parse JSON to extract project_id (API key is not in this file)
            val jsonObject = JSONObject(json)
            apiKey = jsonObject.optString("private_key_id", "API Key Not Found")
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return apiKey
    }
}
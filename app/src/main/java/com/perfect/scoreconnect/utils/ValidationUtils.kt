package com.perfect.scoreconnect.utils

import android.util.Log

class ValidationUtils {

    companion object {
        val TAG: String = "ValidationUtils"
        /**
         * Checks if the input string has the expected number of parts separated by '|'.
         * @param input The string to check
         * @param expectedParts Expected number of parts (default 3)
         * @return true if count matches expectedParts, false otherwise
         */
        fun checkThreePartFormat(input: String, expectedParts: Int = 3): Boolean {
            val parts = input.split("|")
            val count = parts.size

            Log.d(TAG,"00022200000311 isValid "+input)
            Log.d("ValidationUtils","00022200000311 isValid "+count)
            Log.d("ValidationUtils","00022200000311 expectedParts "+expectedParts)
            println("input = $input")
            println("count = $count")
            println("expectedParts = $expectedParts")

            return count == expectedParts
        }
    }
}

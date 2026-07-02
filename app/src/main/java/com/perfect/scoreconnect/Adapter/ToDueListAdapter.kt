package com.perfect.scoreconnect.Adapter

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.provider.CalendarContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.perfect.scoreconnect.Activity.LoanDetailsActivity
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.PopupThemeHelper
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone


class ToDueListAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    internal var jsonObject: JSONObject? = null

    internal var etdate: EditText? = null
    internal var ettime: EditText? = null
    private var mYear: Int = 0
    private var mMonth: Int = 0
    private var mDay: Int = 0
    private var mHour: Int = 0
    private var mMinute: Int = 0
    internal var yr: Int = 0
    internal var month: Int = 0
    internal var day: Int = 0
    internal var hr: Int = 0
    internal var min: Int = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.overdue_list, parent, false)
        return MainViewHolder(v)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {

                // Apply theme first
                applyTheme(holder)

                val isDark = ThemeManager.isDarkMode(context)

                if (!jsonObject!!.getString("LastCallDays").equals("-1")) {
                    holder.tvLastcall.text =
                        "Last call: " + jsonObject!!.getString("LastCallDays") + " Days ago."
                }
                if (!jsonObject!!.getString("LastSiteVisitDate").isEmpty()) {
                    holder.tvLastvisit.text =
                        "Last Site visited On: " + jsonObject!!.getString("LastSiteVisitDate")
                }
                holder.tvLoanid.text = jsonObject!!.getString("AccountNo")
                val custName = jsonObject!!.getString("Custname")
                holder.tvName.text = custName

                // Avatar initials
                val initials = custName.trim().split("\\s+".toRegex())
                    .filter { it.isNotEmpty() }.take(2)
                    .joinToString("") { it.first().uppercaseChar().toString() }
                holder.tvAvatar.text = initials.ifEmpty { "?" }

                // Status badge — clear any leftover compound drawable from old code
                holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
                holder.tvStatus.visibility = View.GONE
                if (jsonObject!!.getString("Status").equals("2")) {
                    applyStatusBadge(holder.tvStatus, isDark, "sitevisited")
                    holder.tvStatus.text = "SiteVisited"
                    holder.tvStatus.visibility = View.VISIBLE
                } else if (jsonObject!!.getString("Status").equals("1")) {
                    when (jsonObject!!.getString("CallStatus")) {
                        "3" -> {
                            applyStatusBadge(holder.tvStatus, isDark, "notconnected")
                            holder.tvStatus.text = "Not Connected"
                            holder.tvStatus.visibility = View.VISIBLE
                        }
                        "1" -> {
                            applyStatusBadge(holder.tvStatus, isDark, "attended")
                            holder.tvStatus.text = "Attended"
                            holder.tvStatus.visibility = View.VISIBLE
                        }
                        "2" -> {
                            applyStatusBadge(holder.tvStatus, isDark, "notattended")
                            holder.tvStatus.text = "Not Attended"
                            holder.tvStatus.visibility = View.VISIBLE
                        }
                    }
                }

                holder.tvAmount.visibility = View.INVISIBLE

                holder.lnLayout.setTag(position)
                holder.lnLayout.setOnClickListener {
                    try {
                        jsonObject = jsonArray.getJSONObject(position)
                        val i = Intent(context, LoanDetailsActivity::class.java)
                        i.putExtra("SubModule", jsonObject!!.getString("SubModule"))
                        i.putExtra("FK_Account", jsonObject!!.getString("FK_AccountNo"))
                        i.putExtra("ID_Customer", jsonObject!!.getString("ID_Customer"))
                        i.putExtra("AccountNo", jsonObject!!.getString("AccountNo"))
                        i.putExtra("Custname", jsonObject!!.getString("Custname"))
                        i.putExtra("ActionType", "1")
                        context.startActivity(i)
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                }

                // Set Reminder pill click
                holder.llSetReminder.setTag(position)
                holder.llSetReminder.setOnClickListener {
                    try {
                        jsonObject = jsonArray.getJSONObject(position)
                        setReminder(
                            "Set reminder for account: " + jsonObject!!.getString("AccountNo")
                                    + " - " + jsonObject!!.getString("Custname")
                        )
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                }
            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }

    // ── Theming ──────────────────────────────────────────────────────────────

    private fun applyTheme(holder: MainViewHolder) {
        val isDark = ThemeManager.isDarkMode(context)
        val dp = context.resources.displayMetrics.density

        val cardBg     = if (isDark) "#142233" else "#FFFFFF"
        val cardBorder = if (isDark) "#1E3A52" else "#DDE4EE"
        val textColor  = if (isDark) "#D9EAF5" else "#1F2933"
        val mutedColor = if (isDark) "#7A9BB5" else "#7B8794"
        val divColor   = if (isDark) "#1E3A52" else "#DDE4EE"
        val avatarText = if (isDark) "#6EC6F5" else "#145C8A"
        val avatarBg   = if (isDark) "#0E2233" else "#E8F3FB"

        // CardView background
        holder.cardView.setCardBackgroundColor(Color.parseColor(cardBg))

        // Inner layout: solid fill + border
        val innerShape = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 12f * dp
            setColor(Color.parseColor(cardBg))
            setStroke((1f * dp).toInt(), Color.parseColor(cardBorder))
        }
        holder.lnLayout.background = innerShape

        // Text
        holder.tvName.setTextColor(Color.parseColor(textColor))
        holder.tvLoanid.setTextColor(Color.parseColor(textColor))
        holder.tvLastcall.setTextColor(Color.parseColor(mutedColor))
        holder.tvLastvisit.setTextColor(Color.parseColor(mutedColor))
        holder.tvDate.setTextColor(Color.parseColor(mutedColor))

        // Dividers
        val divParsed = Color.parseColor(divColor)
        holder.divider1.setBackgroundColor(divParsed)
        holder.divider2.setBackgroundColor(divParsed)

        // Avatar
        val avatarShape = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor(avatarBg))
        }
        holder.tvAvatar.background = avatarShape
        holder.tvAvatar.setTextColor(Color.parseColor(avatarText))
    }

    private fun applyStatusBadge(tv: TextView, isDark: Boolean, statusType: String) {
        val dp = context.resources.displayMetrics.density
        val (bgHex, txtHex) = when (statusType) {
            "attended"     -> if (isDark) "#0D2B1E" to "#3DD68C" else "#E6F6EF" to "#11845B"
            "sitevisited"  -> if (isDark) "#0E2233" to "#6EC6F5" else "#E8F3FB" to "#145C8A"
            "notconnected" -> if (isDark) "#2A1900" to "#FF9F43" else "#FFF0DF" to "#B85C00"
            else           -> if (isDark) "#2D1117" to "#F97066" else "#FDECEC" to "#D92D20"
        }
        tv.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 10f * dp
            setColor(Color.parseColor(bgHex))
        }
        tv.setTextColor(Color.parseColor(txtHex))
    }

    // ── Reminder ─────────────────────────────────────────────────────────────

    private fun setReminder(title: String) {
        try {
            val layout = LayoutInflater.from(context).inflate(R.layout.reminder_popup, null)
            val isDarkReminder = ThemeManager.isDarkMode(context)
            PopupThemeHelper.applyReminder(layout, isDarkReminder)
            val ll_ok = layout.findViewById(R.id.ll_ok) as LinearLayout
            val ll_cancel = layout.findViewById(R.id.ll_cancel) as LinearLayout
            etdate = layout.findViewById(R.id.etdate) as EditText
            ettime = layout.findViewById(R.id.ettime) as EditText
            val etdis = layout.findViewById(R.id.etdis) as EditText

            etdate!!.setKeyListener(null)
            ettime!!.setKeyListener(null)

            val alertDialog = BottomSheetDialog(context, R.style.CompactBottomSheetDialog)
            alertDialog.setContentView(layout)
            etdis.setText(title + ". Please do the needful actions.")

            val c = Calendar.getInstance()
            val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            val sdf1 = SimpleDateFormat("hh:mm a", Locale.getDefault())
            val sdf2 = SimpleDateFormat("hh:mm", Locale.getDefault())

            yr = c.get(Calendar.YEAR)
            month = c.get(Calendar.MONTH)
            day = c.get(Calendar.DAY_OF_MONTH)
            etdate!!.setText(sdf.format(c.time))
            ettime!!.setText(sdf1.format(c.time))

            val s = sdf2.format(c.time)
            val split = s.split(":".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
            hr = Integer.parseInt(split[0])
            min = Integer.parseInt(split[1])

            ettime!!.setOnClickListener { timeSelector() }
            etdate!!.setOnClickListener { dateSelector() }

            ll_cancel.setOnClickListener {
                Config.Utils.hideSoftKeyBoard(context, it)
                alertDialog.dismiss()
            }
            ll_ok.setOnClickListener {
                Config.Utils.hideSoftKeyBoard(context, it)
                addEvent(yr, month, day, hr, min, etdis.text.toString(), "$title Due Notification")
                alertDialog.dismiss()
            }
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun addEvent(iyr: Int, imnth: Int, iday: Int, ihour: Int, imin: Int, descriptn: String, Title: String) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALENDAR)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(context as Activity, arrayOf(Manifest.permission.WRITE_CALENDAR), 1)
        }
        val cr = context.contentResolver
        val endTime = Calendar.getInstance()
        endTime.set(iyr, imnth, iday, ihour, imin)
        val values = ContentValues().apply {
            put(CalendarContract.Events.DTSTART, endTime.timeInMillis)
            put(CalendarContract.Events.DTEND, endTime.timeInMillis)
            put(CalendarContract.Events.TITLE, Title)
            put(CalendarContract.Events.DESCRIPTION, "[ $descriptn ]")
            put(CalendarContract.Events.CALENDAR_ID, 1)
            put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
            put(CalendarContract.Events.EVENT_LOCATION, "India")
        }
        val uri = cr.insert(CalendarContract.Events.CONTENT_URI, values)
        val reminders = ContentValues().apply {
            put(CalendarContract.Reminders.EVENT_ID, uri!!.lastPathSegment)
            put(CalendarContract.Reminders.METHOD, CalendarContract.Reminders.METHOD_ALERT)
            put(CalendarContract.Reminders.MINUTES, 10)
        }
        cr.insert(CalendarContract.Reminders.CONTENT_URI, reminders)

        val resultView = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_result_message, null)
        val resultSheet = BottomSheetDialog(context, R.style.CompactBottomSheetDialog)
        resultSheet.setContentView(resultView)
        PopupThemeHelper.applyResultMessage(resultView, ThemeManager.isDarkMode(context), true)
        resultView.findViewById<android.widget.TextView>(R.id.tvResultTitle)?.text = "Success"
        resultView.findViewById<android.widget.TextView>(R.id.tvResultMessage)?.text = "Reminder set on calendar successfully."
        resultView.findViewById<android.widget.Button>(R.id.btnResultOk)?.setOnClickListener { resultSheet.dismiss() }
        resultSheet.show()
    }

    fun timeSelector() {
        val c = Calendar.getInstance()
        mHour = c.get(Calendar.HOUR_OF_DAY)
        mMinute = c.get(Calendar.MINUTE)
        TimePickerDialog(context, { _, hourOfDay, minute ->
            ettime!!.setText(String.format("%02d:%02d %s",
                if (hourOfDay == 0) 12 else hourOfDay, minute,
                if (hourOfDay < 12) "am" else "pm"))
            hr = hourOfDay; min = minute
        }, mHour, mMinute, false).show()
    }

    fun dateSelector() {
        try {
            val c = Calendar.getInstance()
            mYear = c.get(Calendar.YEAR); mMonth = c.get(Calendar.MONTH); mDay = c.get(Calendar.DAY_OF_MONTH)
            val dpd = DatePickerDialog(context, { _, year, monthOfYear, dayOfMonth ->
                yr = year; month = monthOfYear; day = dayOfMonth
                etdate!!.setText("$dayOfMonth-${monthOfYear + 1}-$year")
            }, mYear, mMonth, mDay)
            dpd.datePicker.minDate = c.timeInMillis
            dpd.show()
        } catch (e: ParseException) { e.printStackTrace() }
    }

    // ── RecyclerView boilerplate ──────────────────────────────────────────────

    override fun getItemCount(): Int = jsonArray.length()
    override fun getItemId(position: Int): Long = super.getItemId(position)
    override fun getItemViewType(position: Int): Int = position % 2

    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val cardView: CardView        = v as CardView
        val lnLayout: LinearLayout    = v.findViewById(R.id.lnLayout)
        val llValues: LinearLayout    = v.findViewById(R.id.llValues)
        val llSetReminder: LinearLayout = v.findViewById(R.id.llSetIntimation)
        val tvName: TextView          = v.findViewById(R.id.tvName)
        val tvLoanid: TextView        = v.findViewById(R.id.tvLoanid)
        val tvAmount: TextView        = v.findViewById(R.id.tvAmount)
        val tvLastcall: TextView      = v.findViewById(R.id.tvLastcall)
        val tvLastvisit: TextView     = v.findViewById(R.id.tvLastvisit)
        val tvStatus: TextView        = v.findViewById(R.id.tvStatus)
        val tvAvatar: TextView        = v.findViewById(R.id.tvAvatar)
        val tvDate: TextView          = v.findViewById(R.id.tvDate)
        val divider1: View            = v.findViewById(R.id.divider1)
        val divider2: View            = v.findViewById(R.id.divider2)
    }

    fun commSeperator(originalString: String?): String {
        var s = originalString ?: return ""
        if (s.isEmpty()) return ""
        if (s.contains(",")) s = s.replace(",", "")
        val longval = java.lang.Long.parseLong(s)
        val formatter = NumberFormat.getInstance(Locale.US) as DecimalFormat
        formatter.applyPattern("#,##,##,##,###")
        return formatter.format(longval)
    }
}

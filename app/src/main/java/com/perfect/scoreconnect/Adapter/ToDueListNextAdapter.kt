package com.perfect.scoreconnect.Adapter


import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.provider.CalendarContract
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.perfect.scoreconnect.Activity.LoanDetailsActivity
import com.perfect.scoreconnect.Activity.SitevisitRemarkActivity
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.PopupThemeHelper
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.text.*
import java.util.*


class ToDueListNextAdapter(internal var context: Context, internal var jsonArray: JSONArray, internal var strUsername: String) :


    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null
    var lstChk = ArrayList<String>()
    val TAG: String="ToDueListNextAdapter"

    internal var etdate: EditText? = null
    internal var ettime: EditText? = null
    private var mYear: Int =0
    private var mMonth:Int = 0
    private var mDay:Int = 0
    private var mHour:Int = 0
    private var mMinute:Int = 0
    internal var yr: Int =0
    internal var month:Int = 0
    internal var day:Int = 0
    internal var hr:Int = 0
    internal var min:Int = 0
    internal var newDate: Date? = null
    internal var datecurrent:Date? = null
    var sharedPreferences: SharedPreferences? =null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
                R.layout.overdue_listnext, parent, false
        )
        sharedPreferences =context.getSharedPreferences("AccountNo", Context.MODE_PRIVATE)
        vh = MainViewHolder(v)
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {

                // Apply theme
                applyTheme(holder)
                val isDark = ThemeManager.isDarkMode(context)

                if(strUsername.equals("ALL")) {
                    holder.tvAssignee.text ="Assign To: "+jsonObject!!.getString("AgentName")
                }else {
                    holder.tvAssignee.visibility=View.GONE
                }
                if(jsonObject!!.getString("LastCallDays").equals("0")) {
                    holder.tvLastcall.visibility=View.GONE
                }else if(jsonObject!!.getString("LastCallDays").equals("-5")) {
                    holder.tvLastcall.text ="Last call: Today"
                }else {
                    holder.tvLastcall.text =
                        "Last call: " + jsonObject!!.getString("LastCallDays") + " Days ago."
                }
                /*if(!jsonObject!!.getString("LastCallDays").equals("-1")) {
                    holder.tvLastcall.text =
                        "Last call: " + jsonObject!!.getString("LastCallDays") + " Days ago."
                }*/
                if(!jsonObject!!.getString("LastSiteVisitDate").isEmpty()) {
                    holder.tvLastvisit.text =
                        "Last Site visited On: " + jsonObject!!.getString("LastSiteVisitDate")
                }
                holder.tvLoanid.text = jsonObject!!.getString("AccountNo")
                val custName = jsonObject!!.getString("Custname")
                holder.tvName.text = custName
                // Avatar initials
                val initials = custName.trim().split("\\s+".toRegex())
                    .filter { it.isNotEmpty() }
                    .take(2)
                    .joinToString("") { it.first().uppercaseChar().toString() }
                holder.tvAvatar.text = initials.ifEmpty { "?" }

               /* holder.tvAgentnote.text = "Agent Note: "+jsonObject!!.getString("RemarksByUser")
                holder.tvCustnote.text = "Customer Note: "+jsonObject!!.getString("RemarksByParty")*/

//                holder.tvCustnote.text = "Agent Note: "+jsonObject!!.getString("RemarksByUser")
//                holder.tvAgentnote.text = "Customer Note: "+jsonObject!!.getString("RemarksByParty")

//                holder.tvCustnote.text = "Agent Note: "+jsonObject!!.getString("RemarksByParty")
//                holder.tvAgentnote.text = "Customer Note: "+jsonObject!!.getString("RemarksByUser")

                holder.tvCustnote.text = "Customer Note: "+jsonObject!!.getString("RemarksByParty")
                holder.tvAgentnote.text = "Agent Note: "+jsonObject!!.getString("RemarksByUser")

                val dateValue = jsonObject!!.getString("ReqDate")
             //  val dateValue ="29-12-2021 00:00:00"
                if(!dateValue.equals(""))
                {
               /*     val sdf = SimpleDateFormat("dd-MM-yyyy hh:mm:ss")

                    var date: Date? = null
                    try {
                        date = sdf.parse(dateValue)
                    } catch (e: ParseException) {
                        // TODO Auto-generated catch block
                        e.printStackTrace()
                    }

                    val formatter: DateFormat = SimpleDateFormat("dd-MM-yyyy")
                    val today: String = formatter.format(date)*/

                   /* val dateFormatter = SimpleDateFormat("dd-MM-yyyy")
                    val sa = dateFormatter.format(date)*/

                   // holder.tvDate.text = "Date:"+today
                    holder.tvDate.text = "Date:"+dateValue

                }
                else{
                    holder.tvDate.visibility = View.GONE
                }







                holder.txtv_Amt.text = "Amount: ₹ "+jsonObject!!.getString("DemandPrn")

                holder.tvStatus.visibility = View.GONE
                holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
                if(jsonObject!!.getString("Status").equals("2")){
                    applyStatusBadge(holder.tvStatus, isDark, "sitevisited")
                    holder.tvStatus.text = "SiteVisited"
                    holder.tvStatus.visibility=View.VISIBLE
                }else if(jsonObject!!.getString("Status").equals("1")){
                     if(jsonObject!!.getString("CallStatus").equals("3")){
                        applyStatusBadge(holder.tvStatus, isDark, "notattended")
                        holder.tvStatus.text = "Not Attended"
                        holder.tvStatus.visibility=View.VISIBLE
                    }else if(jsonObject!!.getString("CallStatus").equals("1")){
                        applyStatusBadge(holder.tvStatus, isDark, "attended")
                        holder.tvStatus.text = "Attended"
                        holder.tvStatus.visibility=View.VISIBLE
                    }else if(jsonObject!!.getString("CallStatus").equals("2")){
                        applyStatusBadge(holder.tvStatus, isDark, "notconnected")
                        holder.tvStatus.text = "Not Connected"
                        holder.tvStatus.visibility=View.VISIBLE
                    }
                     else if(jsonObject!!.getString("CallStatus").equals("0")){
                         holder.tvStatus.visibility = View.GONE
                     }
                }
                holder.tvAmount.visibility = View.INVISIBLE

                if(jsonObject!!.getString("SiteVisitRequest").equals("2")){
                    holder.llNeedsitevisit.visibility=View.VISIBLE
                }
                //please don't comment this condition its mandatory
                else if(jsonObject!!.getString("SiteVisitRequest").equals("0"))

                {
                    holder.llNeedsitevisit.visibility=View.GONE
                }

                holder.lnLayout.setTag(position)
                holder.lnLayout.setOnClickListener(View.OnClickListener {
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
                        //    (context as Activity).finish()
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                })


                // Restore pill + checkbox selection state (correct for RecyclerView recycling)
                val acctNo = jsonObject!!.getString("AccountNo")
                val reminderPill = holder.tvReminder as LinearLayout
                val isItemSelected = lstChk.contains(acctNo)
                reminderPill.isSelected = isItemSelected
                holder.tvReminderLabel.setTextColor(
                    if (isItemSelected) android.graphics.Color.WHITE
                    else android.graphics.Color.parseColor("#888888")
                )
                holder.checkbox.setOnCheckedChangeListener(null)
                holder.checkbox.isChecked = isItemSelected

                // Checkbox is the single source of truth for selection state
                holder.checkbox.setOnCheckedChangeListener { _, isChecked ->
                    reminderPill.isSelected = isChecked
                    holder.tvReminderLabel.setTextColor(
                        if (isChecked) android.graphics.Color.WHITE
                        else android.graphics.Color.parseColor("#888888")
                    )
                    try {
                        val acct = jsonArray.getJSONObject(position).getString("AccountNo")
                        if (isChecked) { if (!lstChk.contains(acct)) lstChk.add(acct) }
                        else lstChk.remove(acct)
                        sharedPreferences!!.edit().putString("Set", Gson().toJson(lstChk)).apply()
                        Log.e(TAG, "lstChk_size  " + lstChk.size)
                    } catch (e: JSONException) { e.printStackTrace() }
                }

                /*    if (position == 0) {
                        holder.tvReminder.visibility = View.VISIBLE
                    } else {
                        holder.tvReminder.visibility = View.GONE
                    }*/


                holder.llNeedsitevisit.setTag(position)
                holder.llNeedsitevisit.setOnClickListener(View.OnClickListener {
                    try {
                        jsonObject = jsonArray.getJSONObject(position)
                        val i = Intent(context, SitevisitRemarkActivity::class.java)
                        i.putExtra("SubModule", jsonObject!!.getString("SubModule"))
                        i.putExtra("FK_Account", jsonObject!!.getString("FK_AccountNo"))
                        i.putExtra("AccountNo", jsonObject!!.getString("AccountNo"))
                        i.putExtra("Custname", jsonObject!!.getString("Custname"))
                        i.putExtra("ID_Customer",jsonObject!!.getString("ID_Customer") )
                        i.putExtra("ReqTypeMode", "1")
                        context.startActivity(i)
                        (context as Activity).finish()
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                })

                // Per-item Set Reminder pill — acts as selector (like Set Intimation in defaulters)
                // Clicking it toggles the checkbox, which drives all selection state
                holder.tvReminder.setOnClickListener {
                    holder.checkbox.isChecked = !holder.checkbox.isChecked
                }
            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }

    }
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
        etdis.setText(title + ". Please do the needful actions."
        )
        val c = Calendar.getInstance()
        val sdf = SimpleDateFormat("dd-MM-yyyy")
        val sdf1 = SimpleDateFormat("hh:mm a")
        val sdf2 = SimpleDateFormat("hh:mm")

        yr = c.get(Calendar.YEAR)
        month = c.get(Calendar.MONTH)
        day = c.get(Calendar.DAY_OF_MONTH)
        etdate!!.setText(sdf.format(c.time))
        ettime!!.setText(sdf1.format(c.time))

        val s = sdf2.format(c.time)
        val split = s.split((":").toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        val strhr = split[0]
        val strmin = split[1]
        hr = Integer.parseInt(strhr)
        min = Integer.parseInt(strmin)

        ettime!!.setOnClickListener(View.OnClickListener { timeSelector() })
        etdate!!.setOnClickListener(View.OnClickListener { dateSelector() })

        ll_cancel.setOnClickListener {
            Config.Utils.hideSoftKeyBoard(context, it)
            alertDialog.dismiss() }
            ll_ok.setOnClickListener {
                Config.Utils.hideSoftKeyBoard(context, it)
                addEvent(yr, month, day, hr, min, etdis.text.toString(), title + " Due Notification")
                alertDialog.dismiss()
            }
            alertDialog.show()
        }
        catch (e: Exception) {
        e.printStackTrace()
        }

        }
    fun addEvent(iyr: Int, imnth: Int, iday: Int, ihour: Int, imin: Int, descriptn: String, Title: String) {
        if (ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.WRITE_CALENDAR
                ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                    context as Activity,
                    arrayOf(Manifest.permission.WRITE_CALENDAR),
                    1
            )
        }
        val cr = context.contentResolver
        val beginTime = Calendar.getInstance()
        beginTime.set(2019, 11 - 1, 28, 9, 30)
        val endTime = Calendar.getInstance()
        endTime.set(iyr, imnth, iday, ihour, imin)
        val values = ContentValues()
        values.put(CalendarContract.Events.DTSTART, endTime.timeInMillis)
        values.put(CalendarContract.Events.DTEND, endTime.timeInMillis)
        values.put(CalendarContract.Events.TITLE, Title)
        values.put(CalendarContract.Events.DESCRIPTION, "[ $descriptn ]")
        values.put(CalendarContract.Events.CALENDAR_ID, 1)
        val tz = TimeZone.getDefault()
        values.put(CalendarContract.Events.EVENT_TIMEZONE, tz.id)
        values.put(CalendarContract.Events.EVENT_LOCATION, "India")

        val uri = cr.insert(CalendarContract.Events.CONTENT_URI, values)
        val reminders = ContentValues()
        reminders.put(CalendarContract.Reminders.EVENT_ID, uri!!.lastPathSegment)
        reminders.put(CalendarContract.Reminders.METHOD, CalendarContract.Reminders.METHOD_ALERT)
        reminders.put(CalendarContract.Reminders.MINUTES, 10)
        cr.insert(CalendarContract.Reminders.CONTENT_URI, reminders)


        val resultView = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_result_message, null)
        val resultSheet = BottomSheetDialog(context, R.style.CompactBottomSheetDialog)
        resultSheet.setContentView(resultView)
        PopupThemeHelper.applyResultMessage(resultView, ThemeManager.isDarkMode(context), true)
        resultView.findViewById<android.widget.TextView>(R.id.tvResultTitle)?.text = "Success"
        resultView.findViewById<android.widget.TextView>(R.id.tvResultMessage)?.text = "Due date reminder set on calendar successfully."
        resultView.findViewById<android.widget.Button>(R.id.btnResultOk)?.setOnClickListener { resultSheet.dismiss() }
        resultSheet.show()

    }
    fun timeSelector() {
        val c = Calendar.getInstance()
        mHour = c.get(Calendar.HOUR_OF_DAY)
        mMinute = c.get(Calendar.MINUTE)
        // Launch Time Picker Dialog
        val timePickerDialog = TimePickerDialog(context,
                TimePickerDialog.OnTimeSetListener { view, hourOfDay, minute ->
                    val strDate = String.format(
                            "%02d:%02d %s", if (hourOfDay == 0) 12 else hourOfDay,
                            minute, if (hourOfDay < 12) "am" else "pm"
                    )
                    ettime!!.setText(strDate)
                    hr = hourOfDay
                    min = minute
                }, mHour, mMinute, false
        )
        timePickerDialog.show()
    }
    fun dateSelector() {
        try {
            val sdf = SimpleDateFormat("dd-MM-yyyy")
            val c = Calendar.getInstance()
            mYear = c.get(Calendar.YEAR)
            mMonth = c.get(Calendar.MONTH)
            mDay = c.get(Calendar.DAY_OF_MONTH)
            val datePickerDialog = DatePickerDialog(context,
                    DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                        yr = year
                        month = monthOfYear
                        day = dayOfMonth
                        etdate!!.setText(dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year)
                    }, mYear, mMonth, mDay
            )
            datePickerDialog.datePicker.minDate = c.timeInMillis
            datePickerDialog.show()

        } catch (e: ParseException) {
            e.printStackTrace()
        }

    }

    override fun getItemCount(): Int {
        return jsonArray.length()
    }

    override fun getItemId(position: Int): Long {
        return super.getItemId(position)
    }

    override fun getItemViewType(position: Int): Int {
        return position % 2
    }

    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val cardView: CardView         = v as CardView
        val lnLayout: LinearLayout     = v.findViewById(R.id.lnLayout)
        val llValues: LinearLayout     = v.findViewById(R.id.llValues)
        val llNeedsitevisit: LinearLayout = v.findViewById(R.id.llNeedsitevisit)
        val tvReminder: View           = v.findViewById(R.id.tvReminder)
        val tvReminderLabel: TextView  = v.findViewById(R.id.tvReminderLabel)
        val tvName: TextView           = v.findViewById(R.id.tvName)
        val tvLoanid: TextView         = v.findViewById(R.id.tvLoanid)
        val tvAmount: TextView         = v.findViewById(R.id.tvAmount)
        val tvLastcall: TextView       = v.findViewById(R.id.tvLastcall)
        val tvLastvisit: TextView      = v.findViewById(R.id.tvLastvisit)
        val tvStatus: TextView         = v.findViewById(R.id.tvStatus)
        val tvAvatar: TextView         = v.findViewById(R.id.tvAvatar)
        val tvAssignee: TextView       = v.findViewById(R.id.tvAssignee)
        val tvDate: TextView           = v.findViewById(R.id.tvDate)
        val txtv_Amt: TextView         = v.findViewById(R.id.txtv_Amt)
        val tvAgentnote: TextView      = v.findViewById(R.id.tvAgentnote)
        val tvCustnote: TextView       = v.findViewById(R.id.tvCustnote)
        val checkbox: CheckBox         = v.findViewById(R.id.checkbox)
        val divider1: View             = v.findViewById(R.id.divider1)
        val divider2: View             = v.findViewById(R.id.divider2)
    }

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

        // Inner layout
        holder.lnLayout.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 12f * dp
            setColor(Color.parseColor(cardBg))
            setStroke((1f * dp).toInt(), Color.parseColor(cardBorder))
        }

        // Text colors
        holder.tvName.setTextColor(Color.parseColor(textColor))
        holder.tvLoanid.setTextColor(Color.parseColor(textColor))
        holder.txtv_Amt.setTextColor(Color.parseColor(if (isDark) "#F97066" else "#D92D20"))
        holder.tvLastcall.setTextColor(Color.parseColor(mutedColor))
        holder.tvLastvisit.setTextColor(Color.parseColor(mutedColor))
        holder.tvAgentnote.setTextColor(Color.parseColor(mutedColor))
        holder.tvCustnote.setTextColor(Color.parseColor(mutedColor))
        holder.tvDate.setTextColor(Color.parseColor(mutedColor))
        holder.tvAssignee.setTextColor(Color.parseColor(mutedColor))

        // Dividers
        val divParsed = Color.parseColor(divColor)
        holder.divider1.setBackgroundColor(divParsed)
        holder.divider2.setBackgroundColor(divParsed)

        // Avatar
        holder.tvAvatar.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor(avatarBg))
        }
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

    /*Add comma to a amount string ex: 10024 converted to 10,024*/
    fun commSeperator(originalString: String?): String {
        var originalString = originalString
        if (originalString == null || originalString.isEmpty())
            return ""
        val longval: Long?
        if (originalString.contains(",")) {
            originalString = originalString.replace(",".toRegex(), "")
        }
        longval = java.lang.Long.parseLong(originalString)

        val formatter = NumberFormat.getInstance(Locale.US) as DecimalFormat
        formatter.applyPattern("#,##,##,##,###")
        return formatter.format(longval)
    }


}

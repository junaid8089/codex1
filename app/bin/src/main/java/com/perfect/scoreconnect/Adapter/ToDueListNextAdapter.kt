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
import android.provider.CalendarContract
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.perfect.scoreconnect.Activity.LoanDetailsActivity
import com.perfect.scoreconnect.Activity.SitevisitRemarkActivity
import com.perfect.scoreconnect.Helper.Config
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
            val editor = sharedPreferences!!.edit()
            editor.clear()
            editor.commit()
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {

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
                holder.tvLoanid.text = "Loan Account : "+jsonObject!!.getString("AccountNo")
                holder.tvName.text = jsonObject!!.getString("Custname")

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

                if(jsonObject!!.getString("Status").equals("2")){
                    holder.tvStatus.text = "SiteVisited"
                    holder.tvStatus.visibility=View.VISIBLE
                   // holder.tvStatus.setBackgroundResource(R.drawable.bg2)
                    holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.loan_site_visited, 0, 0, 0)
                }else if(jsonObject!!.getString("Status").equals("1")){
                     if(jsonObject!!.getString("CallStatus").equals("3")){
                        holder.tvStatus.text = "Not Attended"
                       // holder.tvStatus.setBackgroundResource(R.drawable.bg1)
                         holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.loan_not_attend, 0, 0, 0)
                         holder.tvStatus.visibility=View.VISIBLE
                    }else if(jsonObject!!.getString("CallStatus").equals("1")){
                        holder.tvStatus.text = "Attended"
                         holder.tvStatus.visibility=View.VISIBLE
                       // holder.tvStatus.setBackgroundResource(R.drawable.bg3)
                         holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.loan_attended, 0, 0, 0)
                    }else if(jsonObject!!.getString("CallStatus").equals("2")){
                        holder.tvStatus.text = "Not Connected"
                         holder.tvStatus.visibility=View.VISIBLE
                       // holder.tvStatus.setBackgroundResource(R.drawable.bg4)
                         holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.loan_not_connected, 0, 0, 0)
                    }
                     else if(jsonObject!!.getString("CallStatus").equals("0")){
                         holder.tvStatus.visibility = View.GONE
                         // holder.tvStatus.setBackgroundResource(R.drawable.bg4)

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


                holder.checkbox.setTag(position)
                holder.checkbox.setOnCheckedChangeListener { buttonView, isChecked ->
                    if (isChecked) {
                        jsonObject = jsonArray.getJSONObject(position)
                        lstChk.add(jsonObject!!.getString("AccountNo"))
                        val gson = Gson()
                        val json = gson.toJson(lstChk)
                        val editor = sharedPreferences!!.edit()
                        editor.putString("Set", json);
                        editor.commit();
                        Log.e(TAG, "lstChk_size  " + lstChk.size)

                    }
                    else
                    {
                        jsonObject = jsonArray.getJSONObject(position)
                        lstChk.remove(jsonObject!!.getString("AccountNo"))
                        val gson = Gson()
                        val json = gson.toJson(lstChk)
                        val editor = sharedPreferences!!.edit()
                        editor.putString("Set", json);
                        editor.commit();
                        Log.e(TAG, "lstChk_size  " + lstChk.size)
                    }

                    /*if(lstChk.size!=0) {
                            holder.tvReminder.visibility = View.VISIBLE
                    }*/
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

                holder.tvReminder.setTag(position)
                holder.tvReminder.setOnClickListener(View.OnClickListener {
                    try {
                        jsonObject = jsonArray.getJSONObject(position)

                        setReminder("You have set reminder for following defaulters accounts " + lstChk.toString())
//                        lstChk.clear()
                        // holder.checkbox.isChecked = false
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                })
            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }

    }
     private fun setReminder(title: String) {
        try
        {
        val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context)
        val inflater1 = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val layout = inflater1.inflate(R.layout.reminder_popup, null)
        val ll_ok = layout.findViewById(R.id.ll_ok) as LinearLayout
        val ll_cancel = layout.findViewById(R.id.ll_cancel) as LinearLayout
        etdate = layout.findViewById(R.id.etdate) as EditText
        ettime = layout.findViewById(R.id.ettime) as EditText
        val etdis = layout.findViewById(R.id.etdis) as EditText

        etdate!!.setKeyListener(null)
        ettime!!.setKeyListener(null)


        builder.setView(layout)
        val alertDialog = builder.create()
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


        val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context)
        builder.setMessage("Due date reminder set on calender successfully.")
            .setCancelable(false)
            .setPositiveButton(
                    "OK"
            ) { dialog, id -> dialog.dismiss()
//                lstChk.clear()
            }
        val alert = builder.create()
        alert.show()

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
        internal var tvLoanid: TextView
        internal var tvName: TextView
        internal var tvAmount: TextView
        internal var tvCustnote: TextView
        internal var tvAgentnote: TextView
        internal var tvLastcall: TextView
        internal var tvLastvisit: TextView
        internal var tvStatus: TextView
        internal var llValues: LinearLayout
        internal var lnLayout: LinearLayout
        internal var llNeedsitevisit: LinearLayout
        internal var tvReminder: TextView
        internal var checkbox: CheckBox
        internal var tvDate: TextView
        internal var txtv_Amt: TextView
        internal var tvAssignee: TextView


        init {
            tvAssignee = v.findViewById<View>(R.id.tvAssignee) as TextView
            tvDate = v.findViewById<View>(R.id.tvDate) as TextView
            txtv_Amt = v.findViewById<View>(R.id.txtv_Amt) as TextView

            tvLoanid = v.findViewById<View>(R.id.tvLoanid) as TextView
            tvName = v.findViewById<View>(R.id.tvName) as TextView
            tvAmount = v.findViewById<View>(R.id.tvAmount) as TextView
            tvLastcall = v.findViewById<View>(R.id.tvLastcall) as TextView
            tvLastvisit = v.findViewById<View>(R.id.tvLastvisit) as TextView
            tvStatus = v.findViewById<View>(R.id.tvStatus) as TextView
            llValues = v.findViewById<View>(R.id.llValues) as LinearLayout
            lnLayout = v.findViewById<View>(R.id.lnLayout) as LinearLayout
            tvReminder = v.findViewById<View>(R.id.tvReminder) as TextView
            tvAgentnote = v.findViewById<View>(R.id.tvAgentnote) as TextView
            tvCustnote = v.findViewById<View>(R.id.tvCustnote) as TextView
            checkbox = v.findViewById<View>(R.id.checkbox) as CheckBox
            llNeedsitevisit = v.findViewById<View>(R.id.llNeedsitevisit) as LinearLayout
        }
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

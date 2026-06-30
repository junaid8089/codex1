package com.perfect.scoreconnect.Activity

import android.app.DatePickerDialog
import android.app.Dialog
import android.app.ProgressDialog
import android.app.TimePickerDialog
import android.content.ContentValues
import android.content.Context
import android.content.DialogInterface
import com.perfect.scoreconnect.session.SessionDialog
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.provider.CalendarContract
import android.text.Editable
import android.text.TextWatcher
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import java.io.ByteArrayOutputStream
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.RadioButton
import android.widget.RatingBar
import com.perfect.scoreconnect.session.BaseActivity
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import com.google.android.material.bottomsheet.BottomSheetDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.multidex.BuildConfig
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.PopupThemeHelper
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.R
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.IOException
import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.security.KeyManagementException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager


class MoreActivity : BaseActivity(), View.OnClickListener {

    private val TAG = "MoreActivity"
    var mailSubject = "Complaints"
    private var showPin = false
    private var progressDialog: ProgressDialog? = null
    private lateinit var tvVersion: android.widget.TextView
    private var etdate: TextView? = null
    private var ettime: TextView? = null
    private var reminderCalendar: LinearLayout? = null
    private var reminderCalendarDays: LinearLayout? = null
    private var reminderCalendarMonth: TextView? = null
    private var reminderCalendarYear: TextView? = null
    private var reminderTimePicker: LinearLayout? = null
    private var reminderTimeHour: EditText? = null
    private var reminderTimeMinute: EditText? = null
    private var reminderTimeAmPm: TextView? = null
    private var isRenderingReminderTime = false
    private var initialDisplayHour = 12
    private var initialDisplayMinute = 0
    private var initialDisplayAmPm = "AM"
    private val selectedReminderDate = Calendar.getInstance()
    private val visibleReminderMonth = Calendar.getInstance()
    private var displayHour = 12
    private var displayMinute = 0
    private var displayAmPm = "AM"
    private var yr = 0
    private var month = 0
    private var day = 0
    private var hr = 0
    private var min = 0
    private var mYear = 0
    private var mMonth = 0
    private var mDay = 0
    private var mHour = 0
    private var mMinute = 0

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_more)
        applyColorTheme()
        tvVersion = findViewById(R.id.tv_version)
        tvVersion.text = try {
            "Version  :  " + packageManager.getPackageInfo(packageName, 0).versionName
        } catch (e: Exception) {
            "Version  :  --"
        }

        // Load logged-in user name, branch, role into profile card
        val nameSP = applicationContext.getSharedPreferences(com.perfect.scoreconnect.Helper.Config.SHARED_PREF4, 0)
        val userName = nameSP.getString("CustomerName", null)
        if (!userName.isNullOrBlank()) {
            findViewById<android.widget.TextView?>(R.id.tv_more_username)?.text = userName
        }

        val desgSP = applicationContext.getSharedPreferences(com.perfect.scoreconnect.Helper.Config.SHARED_PREF11, 0)
        val designation = desgSP.getString("Designation", null)
        val tvRole = findViewById<android.widget.TextView?>(R.id.tv_more_role)
        if (!designation.isNullOrBlank()) {
            tvRole?.text = designation +","
            tvRole?.visibility = android.view.View.VISIBLE
        } else {
            tvRole?.visibility = android.view.View.GONE
        }

        val branchSP = applicationContext.getSharedPreferences(com.perfect.scoreconnect.Helper.Config.SHARED_PREF10, 0)
        val branchName = branchSP.getString("Branch", null)
        val tvBranch = findViewById<android.widget.TextView?>(R.id.tv_more_branch)
        if (!branchName.isNullOrBlank()) {
            tvBranch?.text = branchName
            tvBranch?.visibility = android.view.View.VISIBLE
        } else {
            tvBranch?.visibility = android.view.View.GONE
        }


        // Load profile avatar from saved Base64 image (CusImage)
        loadProfileAvatar()

        setRegViews()
    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    override fun onResume() {
        super.onResume()
        applyColorTheme()
    }
    private fun loadProfileAvatar() {
        val avatarView = findViewById<ImageView>(R.id.img_more_avatar) ?: return
        try {
            val imgSP = applicationContext.getSharedPreferences(
                com.perfect.scoreconnect.Helper.Config.SHARED_PREF12, 0)
            val cusImage = imgSP.getString("CusImage", null)
            if (!cusImage.isNullOrBlank()) {
                val decodedBytes = Base64.decode(cusImage, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                if (bitmap != null) {
                    val stream = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                    Glide.with(this)
                        .load(stream.toByteArray())
                        .transform(CircleCrop())
                        .placeholder(R.drawable.ic_menu_contact_us)
                        .error(R.drawable.ic_menu_contact_us)
                        .into(avatarView)
                    // Clear tint so photo colour isn't tinted
                    avatarView.imageTintList = null
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    private fun applyColorTheme() {
        val c = ThemeManager.resolve(this)
        val isDark = c.isDark

        val screenBg  = if (isDark) "#1A2B3E" else "#F7F8FA"
        val headerBg  = if (isDark) "#162233" else "#FFFFFF"
        val cardBg    = if (isDark) "#243648" else "#FFFFFF"
        val cardBdr   = if (isDark) "#2E4460" else "#EDF1F6"
        val iconBg    = if (isDark) "#2A3E55" else "#F0F4FA"
        val textMain  = if (isDark) "#FFFFFF" else "#17212B"
        val textMuted = if (isDark) "#7A9AB8" else "#687483"
        val iconTint  = if (isDark) "#A8BECC" else "#1F2A33"
        val arrowTint = if (isDark) "#4A6A88" else "#A4A8AD"

        fun makeCard(bg: String, bdr: String): android.graphics.drawable.GradientDrawable {
            return android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                setColor(android.graphics.Color.parseColor(bg))
                cornerRadius = 16f * resources.displayMetrics.density
                setStroke((1f * resources.displayMetrics.density).toInt(), android.graphics.Color.parseColor(bdr))
            }
        }

        fun makeCircle(bg: String): android.graphics.drawable.GradientDrawable {
            return android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(android.graphics.Color.parseColor(bg))
            }
        }

        // Screen & header backgrounds
        findViewById<android.view.View>(R.id.rl_main)
            .setBackgroundColor(android.graphics.Color.parseColor(screenBg))
        findViewById<android.view.View>(R.id.more_header_section)
            .setBackgroundColor(android.graphics.Color.parseColor(headerBg))

        // Header text + icon
        findViewById<android.widget.TextView?>(R.id.tv_more_title)
            ?.setTextColor(android.graphics.Color.parseColor(textMain))
        findViewById<android.widget.ImageView?>(R.id.img_more_back)
            ?.imageTintList = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor(textMain))

        // Profile card theming
        val profileCard = findViewById<android.view.View?>(R.id.ll_more_profile_card)
        profileCard?.background = makeCard(cardBg, cardBdr)

        val avatarFrame = findViewById<android.widget.FrameLayout?>(R.id.frame_more_avatar)
        avatarFrame?.background = makeCircle(iconBg)
        // Clip children to the oval outline so photo is fully round
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            avatarFrame?.clipToOutline = true
            avatarFrame?.outlineProvider = android.view.ViewOutlineProvider.BACKGROUND
        }

        val avatarIcon = findViewById<android.widget.ImageView?>(R.id.img_more_avatar)
        // Only apply tint if no real photo is loaded (tint would discolour a photo)
        if (avatarIcon?.imageTintList != null || avatarIcon?.drawable == null) {
            avatarIcon?.imageTintList = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor(iconTint))
        }

        findViewById<android.widget.TextView?>(R.id.tv_more_username)
            ?.setTextColor(android.graphics.Color.parseColor(textMain))
        findViewById<android.widget.TextView?>(R.id.tv_more_branch)
            ?.setTextColor(android.graphics.Color.parseColor(textMuted))
        findViewById<android.widget.TextView?>(R.id.tv_more_role)
            ?.setTextColor(android.graphics.Color.parseColor(textMuted))
        findViewById<android.widget.TextView?>(R.id.tv_version)
            ?.setTextColor(android.graphics.Color.parseColor(textMuted))

        val profileArrow = findViewById<android.widget.ImageView?>(R.id.img_profile_arrow)
        profileArrow?.imageTintList = android.content.res.ColorStateList.valueOf(
            android.graphics.Color.parseColor(arrowTint))

        // Card group backgrounds
        listOf(R.id.more_card_group_1, R.id.more_card_group_2, R.id.more_card_group_3).forEach { id ->
            findViewById<android.view.View?>(id)?.background = makeCard(cardBg, cardBdr)
        }

        // Theme each menu row: tint icon, tint arrow, tint icon circle bg, tint title/subtitle
        val rowIds = listOf(
            R.id.tv_more_offline, R.id.tv_contact_us, R.id.tv_more_changempin,
            R.id.tv_more_reports, R.id.tv_more_set_reminder, R.id.tv_more_theme,
            R.id.tv_abt_us, R.id.tv_rate_us, R.id.tv_feed_back, R.id.tv_faq,
            R.id.tv_more_share, R.id.tv_more_logout
        )
        val tintList = android.content.res.ColorStateList.valueOf(
            android.graphics.Color.parseColor(iconTint))
        val arrowTintList = android.content.res.ColorStateList.valueOf(
            android.graphics.Color.parseColor(arrowTint))

        for (rowId in rowIds) {
            val row = findViewById<android.widget.LinearLayout?>(rowId) ?: continue
            for (i in 0 until row.childCount) {
                when (val child = row.getChildAt(i)) {
                    is android.widget.FrameLayout -> {
                        // Icon circle
                        child.background = makeCircle(iconBg)
                        for (j in 0 until child.childCount) {
                            (child.getChildAt(j) as? android.widget.ImageView)
                                ?.imageTintList = tintList
                        }
                    }
                    is android.widget.LinearLayout -> {
                        // Text block: title + subtitle
                        for (j in 0 until child.childCount) {
                            val tv = child.getChildAt(j) as? android.widget.TextView ?: continue
                            if (j == 0) tv.setTextColor(android.graphics.Color.parseColor(textMain))
                            else tv.setTextColor(android.graphics.Color.parseColor(textMuted))
                        }
                    }
                    is android.widget.ImageView -> {
                        // Arrow
                        child.imageTintList = arrowTintList
                    }
                }
            }
        }

        // Sync toggle switch state
        findViewById<androidx.appcompat.widget.SwitchCompat?>(R.id.switch_dark_mode)
            ?.isChecked = isDark
    }

    private fun setRegViews() {
        findViewById<View>(R.id.img_more_back).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_set_reminder).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_reports).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_offline).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_accountsearch).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_starperformer).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_changempin).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_share).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_logout).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_quit).setOnClickListener(this)
        findViewById<View>(R.id.tv_abt_us).setOnClickListener(this)
        findViewById<View>(R.id.tv_contact_us).setOnClickListener(this)
        findViewById<View>(R.id.tv_rate_us).setOnClickListener(this)
        findViewById<View>(R.id.tv_feed_back).setOnClickListener(this)
        findViewById<View>(R.id.tv_faq).setOnClickListener(this)
        findViewById<View>(R.id.tv_more_theme).setOnClickListener(this)
        val accountSearchSP = applicationContext.getSharedPreferences(Config.SHARED_PREF27, 0)
        findViewById<View>(R.id.tv_more_accountsearch).visibility =
            if (accountSearchSP.getString("AccountSearch", null).equals("true")) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    override fun onClick(v: View?) {
        when(v?.id){
            R.id.img_more_back -> finish()
            R.id.tv_more_set_reminder -> setReminder()
            R.id.tv_more_reports -> {
                val intent = Intent(this, ReportActivity::class.java)
                startActivity(intent)
            }
            R.id.tv_more_offline -> {
                val fromSP = applicationContext.getSharedPreferences(Config.SHARED_PREF14, 0)
                val fromEditer = fromSP.edit()
                fromEditer.putString("From", "HOME")
                fromEditer.commit()
                val intent = Intent(this, OfflineModeActivity::class.java)
                startActivity(intent)
            }
            R.id.tv_more_accountsearch -> {
                val intent = Intent(this, AccountSearchActivity::class.java)
                startActivity(intent)
            }
            R.id.tv_more_starperformer -> {
                val intent = Intent(this, StarPerformerListingActivity::class.java)
                startActivity(intent)
            }
            R.id.tv_more_changempin -> {
                showChangeMpinDialog()
            }
            R.id.tv_more_share -> {
                val shareIntent = Intent()
                shareIntent.action = Intent.ACTION_SEND
                shareIntent.type = "text/plain"
                shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.about_us))
                startActivity(Intent.createChooser(shareIntent, "Invite this App to your friends"))
            }
            R.id.tv_more_logout -> doLogout()
            R.id.tv_more_quit -> quit()
            R.id.tv_abt_us -> {
                val intent = Intent(this, AboutUsActivity::class.java)
                startActivity(intent)
            }
            R.id.tv_contact_us -> {
                val intent = Intent(this, ContactUsActivity::class.java)
                startActivity(intent)
            }
            R.id.tv_rate_us -> {
                showRateUsk()
            }
            R.id.tv_feed_back -> {
                showFeedBack()
            }
            R.id.tv_faq -> {
                val intent = Intent(this, FAQActivity::class.java)
                startActivity(intent)
            }
            R.id.tv_more_theme -> {
                val newDark = !ThemeManager.isDarkMode(this)
                ThemeManager.saveDarkMode(this, newDark)
                applyColorTheme()
            }
        }
    }

    private fun setReminder() {
        try {
            val bottomSheetDialog = BottomSheetDialog(this)
            val inflater1 = this.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.reminder_setter, null)
            val llOk = layout.findViewById(R.id.ll_ok) as LinearLayout
            val llCancel = layout.findViewById(R.id.ll_cancel) as LinearLayout
            val ivClose = layout.findViewById(R.id.iv_reminder_close) as ImageView
            etdate = layout.findViewById(R.id.etdate) as TextView
            ettime = layout.findViewById(R.id.ettime) as TextView
            reminderCalendar = layout.findViewById(R.id.ll_reminder_calendar) as LinearLayout
            reminderCalendarDays = layout.findViewById(R.id.ll_calendar_days) as LinearLayout
            reminderCalendarMonth = layout.findViewById(R.id.tv_calendar_month) as TextView
            reminderCalendarYear = layout.findViewById(R.id.tv_calendar_year) as TextView
            reminderTimePicker = layout.findViewById(R.id.ll_reminder_time_picker) as LinearLayout
            reminderTimeHour = layout.findViewById(R.id.tv_time_hour) as EditText
            reminderTimeMinute = layout.findViewById(R.id.tv_time_minute) as EditText
            reminderTimeAmPm = layout.findViewById(R.id.tv_time_ampm) as TextView
            val calendarPrev = layout.findViewById(R.id.tv_calendar_prev) as TextView
            val calendarNext = layout.findViewById(R.id.tv_calendar_next) as TextView
            val hourUp = layout.findViewById(R.id.tv_hour_up) as TextView
            val hourDown = layout.findViewById(R.id.tv_hour_down) as TextView
            val minuteUp = layout.findViewById(R.id.tv_minute_up) as TextView
            val minuteDown = layout.findViewById(R.id.tv_minute_down) as TextView
            val amPmUp = layout.findViewById(R.id.tv_ampm_up) as TextView
            val amPmDown = layout.findViewById(R.id.tv_ampm_down) as TextView
            val timeOk = layout.findViewById(R.id.tv_time_ok) as TextView
            val timeReset = layout.findViewById(R.id.tv_time_reset) as TextView
            val etdis = layout.findViewById(R.id.etdis) as EditText

            etdate!!.keyListener = null
            ettime!!.keyListener = null

            bottomSheetDialog.setContentView(layout)
            val c = Calendar.getInstance()
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.US)
            val sdf1 = SimpleDateFormat("hh:mm a", Locale.US)

            yr = c.get(Calendar.YEAR)
            month = c.get(Calendar.MONTH)
            day = c.get(Calendar.DAY_OF_MONTH)
            selectedReminderDate.time = c.time
            visibleReminderMonth.time = c.time
            etdate!!.text = sdf.format(c.time)
            hr = c.get(Calendar.HOUR_OF_DAY)
            min = c.get(Calendar.MINUTE)
            displayHour = c.get(Calendar.HOUR)
            if (displayHour == 0) displayHour = 12
            displayMinute = min
            displayAmPm = if (c.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
            initialDisplayHour = displayHour
            initialDisplayMinute = displayMinute
            initialDisplayAmPm = displayAmPm
            ettime!!.text = sdf1.format(c.time)

            ettime!!.setOnClickListener { timeSelector() }
            etdate!!.setOnClickListener { dateSelector() }
            reminderCalendarMonth?.setOnClickListener { showMonthPicker(it) }
            reminderCalendarYear?.setOnClickListener { showYearPicker(it) }
            calendarPrev.setOnClickListener {
                visibleReminderMonth.add(Calendar.MONTH, -1)
                renderReminderCalendar()
            }
            calendarNext.setOnClickListener {
                visibleReminderMonth.add(Calendar.MONTH, 1)
                renderReminderCalendar()
            }
            hourUp.setOnClickListener { changeDisplayHour(1) }
            hourDown.setOnClickListener { changeDisplayHour(-1) }
            minuteUp.setOnClickListener { changeDisplayMinute(1) }
            minuteDown.setOnClickListener { changeDisplayMinute(-1) }
            amPmUp.setOnClickListener { toggleDisplayAmPm() }
            amPmDown.setOnClickListener { toggleDisplayAmPm() }
            timeOk.setOnClickListener {
                applyTypedReminderTime()
                reminderTimePicker?.visibility = View.GONE
                val dp = resources.displayMetrics.density
                val dark = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this@MoreActivity)
                ettime?.background = com.perfect.scoreconnect.Helper.PopupThemeHelper.reminderInputBg(dark, dp)
            }
            timeReset.setOnClickListener {
                displayHour = initialDisplayHour
                displayMinute = initialDisplayMinute
                displayAmPm = initialDisplayAmPm
                renderReminderTime()
            }
            reminderTimeHour?.addTextChangedListener(createReminderTimeWatcher(isHour = true))
            reminderTimeMinute?.addTextChangedListener(createReminderTimeWatcher(isHour = false))
            renderReminderCalendar()
            renderReminderTime()

            llCancel.setOnClickListener {
                Config.Utils.hideSoftKeyBoard(this, it)
                bottomSheetDialog.dismiss()
            }
            ivClose.setOnClickListener {
                Config.Utils.hideSoftKeyBoard(this, it)
                bottomSheetDialog.dismiss()
            }
            llOk.setOnClickListener {
                Config.Utils.hideSoftKeyBoard(this, it)
                addEvent(yr, month, day, hr, min, etdis.text.toString(), " Reminder")
                bottomSheetDialog.dismiss()
            }
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applyReminderSetter(
                layout,
                com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this)
            )
            bottomSheetDialog.show()
            bottomSheetDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            bottomSheetDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
                ?.setBackgroundColor(Color.TRANSPARENT)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun addEvent(
        iyr: Int,
        imnth: Int,
        iday: Int,
        ihour: Int,
        imin: Int,
        descriptn: String,
        title: String
    ) {
        val cr = contentResolver
        val endTime = Calendar.getInstance()
        endTime.set(iyr, imnth, iday, ihour, imin)
        val values = ContentValues()
        values.put(CalendarContract.Events.DTSTART, endTime.timeInMillis)
        values.put(CalendarContract.Events.DTEND, endTime.timeInMillis)
        values.put(CalendarContract.Events.TITLE, title)
        values.put(CalendarContract.Events.DESCRIPTION, "[ $descriptn ]")
        values.put(CalendarContract.Events.CALENDAR_ID, 1)
        values.put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
        values.put(CalendarContract.Events.EVENT_LOCATION, "India")

        try {
            val uri = cr.insert(CalendarContract.Events.CONTENT_URI, values)
            val reminders = ContentValues()
            reminders.put(CalendarContract.Reminders.EVENT_ID, uri!!.lastPathSegment)
            reminders.put(CalendarContract.Reminders.METHOD, CalendarContract.Reminders.METHOD_ALERT)
            reminders.put(CalendarContract.Reminders.MINUTES, 10)
            cr.insert(CalendarContract.Reminders.CONTENT_URI, reminders)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val builder = android.app.AlertDialog.Builder(this)
        builder.setMessage("Reminder set successfully.")
            .setCancelable(false)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
        builder.create().show()
    }

    private fun timeSelector() {
        val dp   = resources.displayMetrics.density
        val dark = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this)
        reminderCalendar?.visibility = View.GONE
        etdate?.background = com.perfect.scoreconnect.Helper.PopupThemeHelper.reminderInputBg(dark, dp)
        reminderTimePicker?.visibility =
            if (reminderTimePicker?.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        ettime?.background =
            if (reminderTimePicker?.visibility == View.VISIBLE)
                com.perfect.scoreconnect.Helper.PopupThemeHelper.reminderInputActiveBg(dark, dp)
            else
                com.perfect.scoreconnect.Helper.PopupThemeHelper.reminderInputBg(dark, dp)
    }

    private fun dateSelector() {
        val dp   = resources.displayMetrics.density
        val dark = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this)
        reminderTimePicker?.visibility = View.GONE
        ettime?.background = com.perfect.scoreconnect.Helper.PopupThemeHelper.reminderInputBg(dark, dp)
        reminderCalendar?.visibility =
            if (reminderCalendar?.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        etdate?.background =
            if (reminderCalendar?.visibility == View.VISIBLE)
                com.perfect.scoreconnect.Helper.PopupThemeHelper.reminderInputActiveBg(dark, dp)
            else
                com.perfect.scoreconnect.Helper.PopupThemeHelper.reminderInputBg(dark, dp)
    }

    private fun renderReminderCalendar() {
        val monthFormat = SimpleDateFormat("MMMM", Locale.US)
        val yearFormat = SimpleDateFormat("yyyy", Locale.US)
        reminderCalendarMonth?.text = monthFormat.format(visibleReminderMonth.time)
        reminderCalendarYear?.text = yearFormat.format(visibleReminderMonth.time)
        reminderCalendarDays?.removeAllViews()

        val firstDayOfMonth = visibleReminderMonth.clone() as Calendar
        firstDayOfMonth.set(Calendar.DAY_OF_MONTH, 1)
        val daysInMonth = firstDayOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
        val leadingEmptyDays = firstDayOfMonth.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY

        var currentDay = 1
        val totalCells = leadingEmptyDays + daysInMonth
        val rowCount = Math.ceil(totalCells / 7.0).toInt()

        for (rowIndex in 0 until rowCount) {
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.weightSum = 7f
            reminderCalendarDays?.addView(
                row,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dpToPx(32)
                )
            )

            for (columnIndex in 0 until 7) {
                val cellIndex = rowIndex * 7 + columnIndex
                val dayCell = TextView(this)
                dayCell.gravity = android.view.Gravity.CENTER
                dayCell.textSize = 12f
                dayCell.setTextColor(Color.parseColor("#1C2530"))

                val cellParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                row.addView(dayCell, cellParams)

                if (cellIndex >= leadingEmptyDays && currentDay <= daysInMonth) {
                    val dayOfMonth = currentDay
                    dayCell.text = dayOfMonth.toString()
                    if (isSelectedReminderDay(dayOfMonth)) {
                        dayCell.setTextColor(Color.WHITE)
                        dayCell.background = resources.getDrawable(R.drawable.bg_reminder_date_selected)
                    }
                    dayCell.setOnClickListener {
                        selectReminderDate(dayOfMonth)
                    }
                    currentDay++
                }
            }
        }
    }

    private fun isSelectedReminderDay(dayOfMonth: Int): Boolean {
        return selectedReminderDate.get(Calendar.YEAR) == visibleReminderMonth.get(Calendar.YEAR)
                && selectedReminderDate.get(Calendar.MONTH) == visibleReminderMonth.get(Calendar.MONTH)
                && selectedReminderDate.get(Calendar.DAY_OF_MONTH) == dayOfMonth
    }

    private fun selectReminderDate(dayOfMonth: Int) {
        selectedReminderDate.set(
            visibleReminderMonth.get(Calendar.YEAR),
            visibleReminderMonth.get(Calendar.MONTH),
            dayOfMonth
        )
        yr = selectedReminderDate.get(Calendar.YEAR)
        month = selectedReminderDate.get(Calendar.MONTH)
        day = selectedReminderDate.get(Calendar.DAY_OF_MONTH)
        etdate?.text = SimpleDateFormat("dd MMM yyyy", Locale.US).format(selectedReminderDate.time)
        reminderCalendar?.visibility = View.GONE
        etdate?.background = com.perfect.scoreconnect.Helper.PopupThemeHelper.reminderInputBg(
            com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this),
            resources.displayMetrics.density
        )
        renderReminderCalendar()
    }

    private fun renderReminderTime() {
        isRenderingReminderTime = true
        reminderTimeHour?.setText(String.format(Locale.US, "%02d", displayHour))
        reminderTimeMinute?.setText(String.format(Locale.US, "%02d", displayMinute))
        reminderTimeAmPm?.text = displayAmPm
        hr = if (displayAmPm == "AM") {
            if (displayHour == 12) 0 else displayHour
        } else {
            if (displayHour == 12) 12 else displayHour + 12
        }
        min = displayMinute
        ettime?.text = String.format(Locale.US, "%02d:%02d %s", displayHour, displayMinute, displayAmPm)
        isRenderingReminderTime = false
    }

    private fun changeDisplayHour(delta: Int) {
        applyTypedReminderTime()
        displayHour += delta
        if (displayHour > 12) displayHour = 1
        if (displayHour < 1) displayHour = 12
        renderReminderTime()
    }

    private fun changeDisplayMinute(delta: Int) {
        applyTypedReminderTime()
        displayMinute += delta
        if (displayMinute > 59) displayMinute = 0
        if (displayMinute < 0) displayMinute = 59
        renderReminderTime()
    }

    private fun toggleDisplayAmPm() {
        applyTypedReminderTime()
        displayAmPm = if (displayAmPm == "AM") "PM" else "AM"
        renderReminderTime()
    }

    private fun createReminderTimeWatcher(isHour: Boolean): TextWatcher {
        return object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (isRenderingReminderTime) return
                val typedValue = s?.toString()?.toIntOrNull() ?: return
                if (isHour) {
                    if (typedValue > 12) {
                        updateTypedTimeValue(reminderTimeHour, 12)
                    } else if (typedValue > 0) {
                        displayHour = typedValue
                        updateTimeFieldText()
                    }
                } else {
                    when {
                        typedValue == 60 -> updateTypedTimeValue(reminderTimeMinute, 59)
                        typedValue > 59 -> updateTypedTimeValue(reminderTimeMinute, 59)
                        else -> {
                            displayMinute = typedValue
                            updateTimeFieldText()
                        }
                    }
                }
            }
        }
    }

    private fun updateTypedTimeValue(editText: EditText?, value: Int) {
        isRenderingReminderTime = true
        editText?.setText(String.format(Locale.US, "%02d", value))
        editText?.setSelection(editText.text.length)
        isRenderingReminderTime = false
        applyTypedReminderTime()
    }

    private fun applyTypedReminderTime() {
        val typedHour = reminderTimeHour?.text?.toString()?.toIntOrNull()
        val typedMinute = reminderTimeMinute?.text?.toString()?.toIntOrNull()
        displayHour = when {
            typedHour == null || typedHour < 1 -> 12
            typedHour > 12 -> 12
            else -> typedHour
        }
        displayMinute = when {
            typedMinute == null || typedMinute < 0 -> 0
            typedMinute == 60 -> 0
            typedMinute > 59 -> 59
            else -> typedMinute
        }
        renderReminderTime()
    }

    private fun updateTimeFieldText() {
        hr = if (displayAmPm == "AM") {
            if (displayHour == 12) 0 else displayHour
        } else {
            if (displayHour == 12) 12 else displayHour + 12
        }
        min = displayMinute
        ettime?.text = String.format(Locale.US, "%02d:%02d %s", displayHour, displayMinute, displayAmPm)
    }

    private fun dpToPx(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun showMonthPicker(anchor: View) {
        val monthPicker = PopupMenu(this, anchor)
        val months = DateFormatSymbols(Locale.US).months
        for (index in 0 until 12) {
            monthPicker.menu.add(0, index, index, months[index])
        }
        monthPicker.setOnMenuItemClickListener { item ->
            updateVisibleCalendarMonth(item.itemId, visibleReminderMonth.get(Calendar.YEAR))
            true
        }
        monthPicker.show()
    }

    private fun showYearPicker(anchor: View) {
        val yearPicker = PopupMenu(this, anchor)
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val endYear = currentYear + 20
        for (year in currentYear..endYear) {
            yearPicker.menu.add(year.toString())
        }
        yearPicker.setOnMenuItemClickListener { item ->
            updateVisibleCalendarMonth(visibleReminderMonth.get(Calendar.MONTH), item.title.toString().toInt())
            true
        }
        yearPicker.show()
    }

    private fun updateVisibleCalendarMonth(newMonth: Int, newYear: Int) {
        visibleReminderMonth.set(Calendar.YEAR, newYear)
        visibleReminderMonth.set(Calendar.MONTH, newMonth)
        visibleReminderMonth.set(Calendar.DAY_OF_MONTH, 1)
        renderReminderCalendar()
    }

    private fun doLogout() {
        val dialog = com.google.android.material.bottomsheet.BottomSheetDialog(this, R.style.CompactBottomSheetDialog)
        dialog.setContentView(R.layout.logout_popup)
        PopupThemeHelper.applyQuitLogout(dialog.findViewById<View>(R.id.rl_main)!!, ThemeManager.isDarkMode(this), dialog.window)
        val btnYes = dialog.findViewById<Button>(R.id.btnYes)!!
        val btnNo = dialog.findViewById<Button>(R.id.btnNo)!!
        btnNo.setOnClickListener { dialog.dismiss() }
        btnYes.setOnClickListener {
            dialog.dismiss()
            Config.dologoutchanges(this@MoreActivity)
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
        dialog.show()
    }

    private fun quit() {
        val dialog = com.google.android.material.bottomsheet.BottomSheetDialog(this, R.style.CompactBottomSheetDialog)
        dialog.setContentView(R.layout.quit_popup)
        dialog.setCancelable(false)
        PopupThemeHelper.applyQuitLogout(dialog.findViewById<View>(R.id.rl_main)!!, ThemeManager.isDarkMode(this), dialog.window)
        val btnYes = dialog.findViewById<Button>(R.id.btn_Yes)!!
        val btnNo  = dialog.findViewById<Button>(R.id.btn_No)!!
        btnNo.setOnClickListener { dialog.dismiss() }
        btnYes.setOnClickListener {
            dialog.dismiss()
            finishAffinity()
        }
        dialog.show()
    }

    private fun showChangeMpinDialog() {
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(R.layout.activity_changempin)

        // ── Light / Dark theme ──────────────────────────────────────────
        val tc      = com.perfect.scoreconnect.Helper.ThemeManager.resolve(this)
        val isDark  = tc.isDark
        val sheetBg   = android.graphics.Color.parseColor(if (isDark) "#162233" else "#FFFFFF")
        val textMain  = android.graphics.Color.parseColor(if (isDark) "#FFFFFF" else "#1F2937")
        val textMuted = android.graphics.Color.parseColor(if (isDark) "#7A9AB8" else "#6B7280")
        val labelCol  = android.graphics.Color.parseColor(if (isDark) "#7A9AB8" else "#4A5568")
        val cardBg    = android.graphics.Color.parseColor(if (isDark) "#1E3248" else "#FFFFFF")
        val cardBorder= android.graphics.Color.parseColor(if (isDark) "#2E4460" else "#E2E8F0")
        val tipBg     = android.graphics.Color.parseColor(if (isDark) "#112240" else "#F0F4FF")
        val etTextCol = android.graphics.Color.parseColor(if (isDark) "#FFFFFF" else "#1A202C")
        val etHintCol = android.graphics.Color.parseColor(if (isDark) "#4A6A8A" else "#A0AEC0")

        // Root background
        dialog.findViewById<android.view.View>(R.id.rl_main)?.setBackgroundColor(sheetBg)

        // Header text
        dialog.findViewById<android.widget.TextView>(R.id.tvtitle)?.setTextColor(textMain)
        dialog.findViewById<android.widget.TextView>(R.id.tvMpinSubtitle)?.setTextColor(textMuted)

        // Input card backgrounds (programmatic rounded rect)
        val cardShape = { v: android.view.View ->
            val d = android.graphics.drawable.GradientDrawable()
            d.setColor(cardBg)
            d.setStroke(2, cardBorder)
            d.cornerRadius = 12 * resources.displayMetrics.density
            v.background = d
        }
        listOf(R.id.cardOldPin, R.id.cardNewPin, R.id.cardConfirmPin).forEach {
            dialog.findViewById<android.view.View>(it)?.let { v -> cardShape(v) }
        }

        // PIN field labels
        listOf(R.id.tvLabelOld, R.id.tvLabelNew, R.id.tvLabelConfirm).forEach {
            dialog.findViewById<android.widget.TextView>(it)?.setTextColor(labelCol)
        }

        // EditText colours
        listOf(R.id.etxt_OldPin, R.id.etxt_NewPin, R.id.etxt_ConfirmPin).forEach {
            val et = dialog.findViewById<android.widget.EditText>(it)
            et?.setTextColor(etTextCol)
            et?.setHintTextColor(etHintCol)
        }

        // Security tip box
        val tipShape = android.graphics.drawable.GradientDrawable()
        tipShape.setColor(tipBg)
        tipShape.cornerRadius = 12 * resources.displayMetrics.density
        dialog.findViewById<android.view.View>(R.id.securityTipContainer)?.background = tipShape
        dialog.findViewById<android.widget.TextView>(R.id.tvSecurityTipTitle)?.setTextColor(textMain)
        dialog.findViewById<android.widget.TextView>(R.id.tvSecurityTipBody)?.setTextColor(textMuted)
        // ───────────────────────────────────────────────────────────────

        val chngempinBtn = dialog.findViewById<Button>(R.id.btnChangempin)   ?: run { dialog.dismiss(); return }
        val etxtOldPin    = dialog.findViewById<EditText>(R.id.etxt_OldPin)     ?: run { dialog.dismiss(); return }
        val etxtConfirmPin= dialog.findViewById<EditText>(R.id.etxt_ConfirmPin) ?: run { dialog.dismiss(); return }
        val etxtNewPin    = dialog.findViewById<EditText>(R.id.etxt_NewPin)     ?: run { dialog.dismiss(); return }
        val imgvPin1 = dialog.findViewById<ImageView>(R.id.imgv_pin1)
        val imgvPin2 = dialog.findViewById<ImageView>(R.id.imgv_pin2)
        val imgvPin3 = dialog.findViewById<ImageView>(R.id.imgv_pin3)
        val btnClose = dialog.findViewById<View>(R.id.btn_close)

        btnClose?.setOnClickListener {
            dialog.dismiss()
        }

        etxtOldPin.transformationMethod = PasswordTransformationMethod()
        etxtNewPin.transformationMethod = PasswordTransformationMethod()
        etxtConfirmPin.transformationMethod = PasswordTransformationMethod()
        imgvPin1?.setImageResource(R.drawable.ic_visibility_off)
        imgvPin2?.setImageResource(R.drawable.ic_visibility_off)
        imgvPin3?.setImageResource(R.drawable.ic_visibility_off)

        imgvPin1?.setOnClickListener {
            togglePinVisibility(etxtOldPin, imgvPin1)
        }
        imgvPin2?.setOnClickListener {
            togglePinVisibility(etxtNewPin, imgvPin2)
        }
        imgvPin3?.setOnClickListener {
            togglePinVisibility(etxtConfirmPin, imgvPin3)
        }

        chngempinBtn.setOnClickListener {
            Config.Utils.hideSoftKeyBoard(this@MoreActivity, it)
            val oldpin = etxtOldPin.text.toString()
            val newpin = etxtNewPin.text.toString()
            val confirm = etxtConfirmPin.text.toString()

            if (oldpin.trim().length != 6) {
                Toast.makeText(applicationContext, "Please enter 6 digit Old PIN", Toast.LENGTH_LONG).show()
            } else if (newpin.trim().length != 6) {
                Toast.makeText(applicationContext, "Please enter minimum 6 digit New PIN", Toast.LENGTH_LONG).show()
            } else if (confirm.trim().isEmpty()) {
                Toast.makeText(applicationContext, "Please enter Confirm New PIN", Toast.LENGTH_LONG).show()
            } else if (newpin != confirm) {
                Toast.makeText(applicationContext, "Pin mismatch", Toast.LENGTH_LONG).show()
            } else {
                changeMPIN(confirm, oldpin, dialog)
            }
        }
        dialog.show()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            ?.setBackgroundColor(Color.TRANSPARENT)
    }


    private fun togglePinVisibility(editText: EditText, imageView: ImageView) {
        if (editText.transformationMethod is PasswordTransformationMethod) {
            editText.transformationMethod = null
            imageView.setImageResource(R.drawable.ic_visibility)
        } else {
            editText.transformationMethod = PasswordTransformationMethod()
            imageView.setImageResource(R.drawable.ic_visibility_off)
        }
        editText.setSelection(editText.text.length)
    }

    private fun changeMPIN(confirm: String, oldpin: String, dialog: Dialog) {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                val commonApiPref: SharedPreferences = applicationContext
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val commonAPI = commonApiPref.getString("CommonAPI", null)
                val commonApiUrlPref: SharedPreferences = applicationContext
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val commonAPIURL = commonApiUrlPref.getString("CommonAPIURL", null)
                val commonCodePref: SharedPreferences = applicationContext
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = commonCodePref.getString("commonappcode", null)

                progressDialog = ProgressDialog(this@MoreActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()

                try {
                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder().setLenient().create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()
                    val sharedPref1 = getSharedPreferences(Config.SHARED_PREF1, 0)
                    val sharedPref2 = getSharedPreferences(Config.SHARED_PREF2, 0)
                    val odmonuser = sharedPref1.getString("FK_OdMonUsers", null)
                    val customer = sharedPref2.getString("FK_Customer", null)
                    val tokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                    val token = tokenSP.getString("Token", null) ?: ""

                    val requestObject = JSONObject()
                    requestObject.put("Token", tokenSP.getString("Token", null))
                    requestObject.put("Reqmode", "5")
                    requestObject.put("FK_OdMonUsers", odmonuser)
                    requestObject.put("OldMPIN", oldpin)
                    requestObject.put("MPIN", confirm)
                    requestObject.put("FK_customer", customer)
                    requestObject.put("BankKey", commonCode)
                    requestObject.put("CommonAPIURL", commonAPIURL)
                    requestObject.put("CommonAPI", commonAPI)
                    Log.e(TAG, "requestObject1   changeMPIN    $requestObject")

                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject.toString()
                    )
                    val apiService = retrofit.create(ApiInterface::class.java)
                    val call = apiService.getChangeMPIN("perfect_url", token, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response: Response<String>) {
                            progressDialog?.dismiss()
                            try {
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("MPINInfodet")
                                if (jObject.getString("StatusCode") == "0") {
                                    val mpinSP = applicationContext.getSharedPreferences(Config.SHARED_PREF13, 0)
                                    val mpinEditer = mpinSP.edit()
                                    mpinEditer.putString("Mpin", jobjt.getString("MPIN"))
                                    mpinEditer.commit()
                                    dialog.dismiss()
                                    Toast.makeText(applicationContext, jobjt.getString("ResponseMessage"), Toast.LENGTH_LONG).show()
                                } else if (jObject.getString("StatusCode") == "1") {
                                    showMessageDialog(jobjt.getString("ResponseMessage")) {
                                        Config.dologoutchanges(this@MoreActivity)
                                        startActivity(Intent(this@MoreActivity, SplashActivity::class.java))
                                        finish()
                                    }
                                } else {
                                    showMessageDialog(jobjt.getString("ResponseMessage"))
                                }
                            } catch (e: Exception) {
                                showTechnicalIssue(e)
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog?.dismiss()
                            showTechnicalIssue(t)
                        }
                    })
                } catch (e: Exception) {
                    progressDialog?.dismiss()
                    showTechnicalIssue(e)
                }
            }
            false -> {
                Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun showMessageDialog(message: String, onOk: (() -> Unit)? = null) {
        val dialogBuilder = android.app.AlertDialog.Builder(this@MoreActivity, R.style.MyDialogTheme)
        dialogBuilder.setMessage(message)
            .setCancelable(false)
            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, _ ->
                dialog.dismiss()
                onOk?.invoke()
            })
        val alert = dialogBuilder.create()
        alert.show()
        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
        pbutton.setTextColor(Color.RED)
    }

    private fun showTechnicalIssue(error: Throwable) {
        Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT).show()
        Log.e(TAG, "Some technical issues. ${error.message}", error)
    }

    private fun getHostnameVerifier(): HostnameVerifier {
        return HostnameVerifier { _, _ -> true }
    }

    private fun getWrappedTrustManagers(trustManagers: Array<TrustManager>): Array<TrustManager> {
        val originalTrustManager = trustManagers[0] as X509TrustManager
        return arrayOf(object : X509TrustManager {
            override fun getAcceptedIssuers(): Array<X509Certificate> {
                return originalTrustManager.acceptedIssuers
            }

            override fun checkClientTrusted(certs: Array<X509Certificate>?, authType: String) {
                try {
                    if (certs != null && certs.isNotEmpty()) {
                        certs[0].checkValidity()
                    } else {
                        originalTrustManager.checkClientTrusted(certs, authType)
                    }
                } catch (e: CertificateException) {
                    Log.w("checkClientTrusted", e.toString())
                }
            }

            override fun checkServerTrusted(certs: Array<X509Certificate>?, authType: String) {
                try {
                    if (certs != null && certs.isNotEmpty()) {
                        certs[0].checkValidity()
                    } else {
                        originalTrustManager.checkServerTrusted(certs, authType)
                    }
                } catch (e: CertificateException) {
                    Log.w("checkServerTrusted", e.toString())
                }
            }
        })
    }

    @Throws(
        CertificateException::class,
        KeyStoreException::class,
        IOException::class,
        NoSuchAlgorithmException::class,
        KeyManagementException::class
    )
    private fun getSSLSocketFactory(): SSLSocketFactory {
        val cf = CertificateFactory.getInstance("X.509")
        val caInput = applicationContext.assets.open(Config.CERT_NAME)
        val ca = cf.generateCertificate(caInput)
        caInput.close()
        val keyStore = KeyStore.getInstance("BKS")
        keyStore.load(null, null)
        keyStore.setCertificateEntry("ca", ca)
        val tmfAlgorithm = TrustManagerFactory.getDefaultAlgorithm()
        val tmf = TrustManagerFactory.getInstance(tmfAlgorithm)
        tmf.init(keyStore)
        val wrappedTrustManagers = getWrappedTrustManagers(tmf.trustManagers)
        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(null, wrappedTrustManagers, null)
        return sslContext.socketFactory
    }

    private fun sendMail(subject: String, msg: String)
    {
        val to = "pssappfeedback@gmail.com"
        val subject = subject
        val message = msg

        val intent = Intent(Intent.ACTION_SEND)
        val addressees = arrayOf(to)
        intent.putExtra(Intent.EXTRA_EMAIL, addressees)
        intent.putExtra(Intent.EXTRA_SUBJECT, subject)
        intent.putExtra(Intent.EXTRA_TEXT, message)
        intent.setType("message/rfc822")
        startActivity(Intent.createChooser(intent, "Send Email using:"))
    }
    private fun showFeedBack() {
        val dialog = com.google.android.material.bottomsheet.BottomSheetDialog(this, R.style.FullScreenBottomSheetDialog)
        dialog.setContentView(R.layout.feed_back)
        dialog.setCancelable(true)

        // Theme values
        val c      = com.perfect.scoreconnect.Helper.ThemeManager.resolve(this)
        val isDark = c.isDark
        val dp     = resources.displayMetrics.density
        val sheetBg     = android.graphics.Color.parseColor(if (isDark) "#162233" else "#FFFFFF")
        val textMain    = android.graphics.Color.parseColor(if (isDark) "#FFFFFF" else "#17212B")
        val textMuted   = android.graphics.Color.parseColor(if (isDark) "#7A9AB8" else "#687483")
        val handleCol   = android.graphics.Color.parseColor(if (isDark) "#2E4460" else "#DEE2E6")
        val inputBg     = if (isDark) "#1A2E45" else "#F8F9FA"
        val inputBdr    = if (isDark) "#2A4060" else "#DDE4EE"
        val cardNormBg  = if (isDark) "#1A2E45" else "#F8F9FA"
        val cardNormBdr = if (isDark) "#2A4060" else "#DDE4EE"
        val cardSelBg   = if (isDark) "#1B3A5C" else "#EEF2FF"
        val cardSelBdr  = if (isDark) "#3B5BDB" else "#3B5BDB"
        val hintCol     = android.graphics.Color.parseColor(if (isDark) "#4A6A8A" else "#AAAAAA")

        // Root sheet background
        dialog.findViewById<android.view.View>(R.id.rl_main)?.setBackgroundColor(sheetBg)

        // Handle bar
        dialog.findViewById<android.view.View>(R.id.fbHandleBar)?.setBackgroundColor(handleCol)

        // Texts
        dialog.findViewById<android.widget.TextView>(R.id.tvFbTitle)?.setTextColor(textMain)
        dialog.findViewById<android.widget.TextView>(R.id.tvFbSubtitle)?.setTextColor(textMuted)
        dialog.findViewById<android.widget.TextView>(R.id.tvFbCatLabel)?.setTextColor(textMain)
        dialog.findViewById<android.widget.TextView>(R.id.tvFbOpinion)?.setTextColor(textMain)

        // EditText background + text colours
        val etShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            cornerRadius = 10f * dp
            setColor(android.graphics.Color.parseColor(inputBg))
            setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(inputBdr))
        }
        dialog.findViewById<android.widget.EditText>(R.id.etMSG)?.apply {
            background = etShape
            setTextColor(textMain)
            setHintTextColor(hintCol)
        }

        // Char counter
        dialog.findViewById<android.widget.TextView>(R.id.tvCharCount)?.setTextColor(hintCol)

        // Submit button (always blue)
        val btnShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            cornerRadius = 12f * dp
            setColor(android.graphics.Color.parseColor("#3B5BDB"))
        }
        dialog.findViewById<android.widget.Button>(R.id.btnOk)?.background = btnShape

        val msg       = dialog.findViewById<EditText>(R.id.etMSG)
        val tvCount   = dialog.findViewById<android.widget.TextView>(R.id.tvCharCount)
        val cardSugg  = dialog.findViewById<android.view.View>(R.id.cardSuggestion)
        val cardCompl = dialog.findViewById<android.view.View>(R.id.cardComplaint)
        val cardOth   = dialog.findViewById<android.view.View>(R.id.cardOthers)
        val rbSugg    = dialog.findViewById<RadioButton>(R.id.rb_suggetions)
        val rbCompl   = dialog.findViewById<RadioButton>(R.id.rb_complaints)
        val rbOth     = dialog.findViewById<RadioButton>(R.id.rb_others)

        mailSubject = "Suggestions"

        fun cardBg(isSelected: Boolean): android.graphics.drawable.GradientDrawable {
            val bg  = if (isSelected) cardSelBg  else cardNormBg
            val bdr = if (isSelected) cardSelBdr else cardNormBdr
            return android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 12f * dp
                setColor(android.graphics.Color.parseColor(bg))
                setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(bdr))
            }
        }

        fun selectCard(selected: Int) {
            cardSugg?.background  = cardBg(selected == 0)
            cardCompl?.background = cardBg(selected == 1)
            cardOth?.background   = cardBg(selected == 2)
            rbSugg?.isChecked  = selected == 0
            rbCompl?.isChecked = selected == 1
            rbOth?.isChecked   = selected == 2
            mailSubject = when (selected) { 1 -> "Complaints"; 2 -> "Others"; else -> "Suggestions" }
        }

        // Set initial card states
        selectCard(0)

        cardSugg?.setOnClickListener  { selectCard(0) }
        cardCompl?.setOnClickListener { selectCard(1) }
        cardOth?.setOnClickListener   { selectCard(2) }
        rbSugg?.setOnClickListener    { selectCard(0) }
        rbCompl?.setOnClickListener   { selectCard(1) }
        rbOth?.setOnClickListener     { selectCard(2) }

        msg?.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                tvCount?.text = "${s?.length ?: 0}/500"
            }
        })

        dialog.findViewById<Button>(R.id.btnOk)?.setOnClickListener {
            Config.Utils.hideSoftKeyBoard(this@MoreActivity, it)
            if (msg?.text.toString().isEmpty()) {
                msg?.error = "Please type your feedback here"
            } else {
                sendMail(getString(R.string.app_name) + " - " + mailSubject, msg?.text.toString() ?: "")
                dialog.dismiss()
            }
        }

        dialog.findViewById<android.widget.ImageView>(R.id.btn_close)?.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showRateUsk() {
        val dialog = com.google.android.material.bottomsheet.BottomSheetDialog(this, R.style.FullScreenBottomSheetDialog)
        dialog.setContentView(R.layout.rate_us)
        dialog.setCancelable(true)

        // Apply light / dark theme
        val c      = com.perfect.scoreconnect.Helper.ThemeManager.resolve(this)
        val isDark = c.isDark
        val sheetBg    = android.graphics.Color.parseColor(if (isDark) "#162233" else "#FFFFFF")
        val textMain   = android.graphics.Color.parseColor(if (isDark) "#FFFFFF" else "#17212B")
        val textMuted  = android.graphics.Color.parseColor(if (isDark) "#7A9AB8" else "#687483")
        val dividerCol = android.graphics.Color.parseColor(if (isDark) "#1E3248" else "#EDF1F6")
        val handleCol  = android.graphics.Color.parseColor(if (isDark) "#2E4460" else "#DEE2E6")
        val btnBg      = android.graphics.Color.parseColor(if (isDark) "#3B5BDB" else "#3B5BDB")

        // Root sheet background
        dialog.findViewById<android.view.View>(R.id.rl_main)
            ?.setBackgroundColor(sheetBg)

        // Handle bar
        dialog.findViewById<android.view.View>(R.id.rateHandleBar)
            ?.setBackgroundColor(handleCol)

        // Divider
        dialog.findViewById<android.view.View>(R.id.rateDivider)
            ?.setBackgroundColor(dividerCol)

        // Title

        // Text colours
        dialog.findViewById<android.widget.TextView>(R.id.tvRateTitle)
            ?.setTextColor(textMain)
        dialog.findViewById<android.widget.TextView>(R.id.tvRateSubtitle)
            ?.setTextColor(textMuted)
        dialog.findViewById<android.widget.TextView>(R.id.tvRateQuestion)
            ?.setTextColor(textMain)
        dialog.findViewById<android.widget.TextView>(R.id.tvRateFooter)
            ?.setTextColor(textMuted)

        // Submit button colour (always blue)
        val btnOkShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(btnBg)
            cornerRadius = 12f * resources.displayMetrics.density
        }
        dialog.findViewById<android.widget.Button>(R.id.btnOk)
            ?.background = btnOkShape

        // Close button
        dialog.findViewById<android.view.View>(R.id.btn_close)
            ?.setOnClickListener { dialog.dismiss() }

        // Submit button
        dialog.findViewById<android.widget.Button>(R.id.btnOk)
            ?.setOnClickListener {
                val rating = dialog.findViewById<android.widget.RatingBar>(R.id.ratingBar)
                    ?.rating ?: 0f
                if (rating == 0f) {
                    android.widget.Toast.makeText(
                        applicationContext,
                        "Please select a rating",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                } else {
                    try {
                        val marketIntent = Intent(
                            Intent.ACTION_VIEW,
                            android.net.Uri.parse("market://details?id=$packageName")
                        )
                        startActivity(marketIntent)
                    } catch (e: android.content.ActivityNotFoundException) {
                        startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                android.net.Uri.parse(
                                    "https://play.google.com/store/apps/details?id=$packageName"
                                )
                            )
                        )
                    }
                    dialog.dismiss()
                }
            }

        dialog.show()
    }
}

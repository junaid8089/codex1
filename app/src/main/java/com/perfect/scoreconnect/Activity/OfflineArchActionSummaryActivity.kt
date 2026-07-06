package com.perfect.scoreconnect.Activity

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.session.BaseActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.perfect.scoreconnect.Adapter.OfflineSiteVisitAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.Model.SiteVisitModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_offlineactionsummary.*
import org.json.JSONArray

class OfflineArchActionSummaryActivity : BaseActivity(), View.OnClickListener {

    lateinit var dbHelper: DBHandler
    internal var sitevisitlist = ArrayList<SiteVisitModel>()
    var jsnarray = JSONArray()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_offlineactionsummary)

        dbHelper = DBHandler(this)
        sitevisitlist = ArrayList(dbHelper.readAllArchData())

        sitevisit_data_list.visibility = View.VISIBLE
        val gson = Gson()
        val listString = gson.toJson(sitevisitlist, object : TypeToken<ArrayList<SiteVisitModel>>() {}.type)
        jsnarray = JSONArray(listString)

        val lLayout = GridLayoutManager(this@OfflineArchActionSummaryActivity, 1)
        sitevisit_data_list!!.layoutManager = lLayout as RecyclerView.LayoutManager?
        sitevisit_data_list!!.setHasFixedSize(true)

        val isDark = ThemeManager.isDarkMode(this)
        val adapter = OfflineSiteVisitAdapter(this@OfflineArchActionSummaryActivity, jsnarray, isDark)
        sitevisit_data_list!!.adapter = adapter

        applyColorTheme(isDark)
        setRegViews()
    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        // Sync bar is not applicable for archived data
        llArchSync.visibility = View.GONE
    }

    private fun applyColorTheme(isDark: Boolean) {
        val dp = resources.displayMetrics.density

        val screenBg   = if (isDark) "#0D1B2E" else "#F0F4F8"
        val toolbarBg  = if (isDark) "#0A1623" else "#FFFFFF"
        val toolbarBdr = if (isDark) "#1A2E45" else "#E5E9EE"
        val textMain   = if (isDark) "#FFFFFF" else "#1F2933"
        val textMuted  = if (isDark) "#6B84A0" else "#7B8794"
        val stripBg    = if (isDark) "#142233" else "#FFFFFF"
        val stripBdr   = if (isDark) "#1E3450" else "#DDE4EE"
        val countBg    = if (isDark) "#1B4070" else "#145C8A"

        // Screen background
        findViewById<View>(R.id.rl_main)
            .setBackgroundColor(Color.parseColor(screenBg))

        // Toolbar
        (findViewById<View>(R.id.header) as? LinearLayout)?.background =
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(Color.parseColor(toolbarBg))
                setStroke((1f * dp).toInt(), Color.parseColor(toolbarBdr))
            }

        // Toolbar title — override to "Archived Actions"
        (findViewById<View>(R.id.tvScreenTitle) as? TextView)?.apply {
            text = "Archived Actions"
            setTextColor(Color.parseColor(textMain))
        }

        // Toolbar icon tint
        val iconTint = if (isDark) ColorStateList.valueOf(Color.WHITE) else null
        listOf(R.id.imback, R.id.imHome).forEach { id ->
            (findViewById<View>(id) as? ImageView)?.imageTintList = iconTint
        }

        // Count strip
        (findViewById<View>(R.id.llCountStrip) as? LinearLayout)?.background =
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 10f * dp
                setColor(Color.parseColor(stripBg))
                setStroke((1f * dp).toInt(), Color.parseColor(stripBdr))
            }
        (findViewById<View>(R.id.tvPendingLabel) as? TextView)?.apply {
            text = "Archived Records"
            setTextColor(Color.parseColor(textMuted))
        }
        (findViewById<View>(R.id.tvCount) as? TextView)?.apply {
            text = jsnarray.length().toString()
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor(countBg))
            }
        }
    }

    @SuppressLint("ResourceAsColor")
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.imback -> super.onBackPressed()
            R.id.imHome -> {
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
        }
    }
}

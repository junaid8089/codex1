package com.perfect.scoreconnect.Activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.perfect.scoreconnect.session.BaseActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.google.android.material.tabs.TabLayout
import com.perfect.scoreconnect.Fragment.TodoListNext
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.PopupThemeHelper
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.R
import java.util.*

class TodoListActivity : BaseActivity(), View.OnClickListener {

    val TAG: String = "TodoListActivity"
    private var tabLayout: TabLayout? = null
    private var viewPager: ViewPager? = null
    private var imSort: ImageView? = null
    private var pagerAdapter: ViewPagerAdapter? = null
    private var currentStatusFilter: String? = null
    private val tabBaseLabels = listOf("Delayed", "Today", "Upcoming")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_todo_list)

        viewPager = findViewById(R.id.viewpager)
        setupViewPager(viewPager!!)

        tabLayout = findViewById(R.id.tabs)
        tabLayout!!.setupWithViewPager(viewPager)
        setupTabResetListener()

        applyColorTheme()   // called AFTER tabLayout is initialised
        setRegViews()
        viewPager!!.currentItem = intent.getIntExtra("tabIndex", 1)
    }

    // Every time a tab (Delayed/Today/Upcoming) is clicked, reset its status sort
    // back to "All" so a filter picked on one tab doesn't silently carry over.
    // IMPORTANT: do NOT call clearOnTabSelectedListeners() here — that would also
    // remove the internal listener setupWithViewPager() attaches to actually switch
    // the ViewPager page when a tab is tapped, breaking tab navigation entirely.
    private fun setupTabResetListener() {
        tabLayout?.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                currentStatusFilter = null
                when (val frag = pagerAdapter?.getFragmentAt(tab.position)) {
                    is TodoListFragment -> frag.applyStatusFilter(null)
                    is TodoListCurrent -> frag.applyStatusFilter(null)
                    is TodoListNext -> frag.applyStatusFilter(null)
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
    }

    // Called by each of the 3 fragments once their to-do list has loaded, so the tab
    // label reads e.g. "Delayed (25)" / "Today (25)" / "Upcoming (25)".
    fun updateTabCount(position: Int, count: Int) {
        val label = tabBaseLabels.getOrNull(position) ?: return
        tabLayout?.getTabAt(position)?.text = "$label ($count)"
    }

    private fun applyColorTheme() {
        val isDark = ThemeManager.isDarkMode(this)
        val dp = resources.displayMetrics.density

        val screenBg   = if (isDark) "#0D1B2E" else "#F0F4F8"
        val toolbarBg  = if (isDark) "#0A1623" else "#FFFFFF"
        val toolbarBdr = if (isDark) "#1A2E45" else "#E5E9EE"
        val btnBg      = if (isDark) "#1E3450" else "#FFFFFF"
        val btnBdr     = if (isDark) "#2A4060" else "#DDE4EE"
        val cardBg     = if (isDark) "#142233" else "#FFFFFF"
        val titleColor = if (isDark) "#FFFFFF" else "#1F2933"
        val tabSelected = if (isDark) "#6EC6F5" else "#145C8A"
        val tabDefault  = if (isDark) "#537A96" else "#687483"

        // Root background
        findViewById<View>(R.id.rl_main)
            .setBackgroundColor(android.graphics.Color.parseColor(screenBg))

        // Toolbar background
        val toolbarShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(android.graphics.Color.parseColor(toolbarBg))
            setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(toolbarBdr))
        }
        findViewById<LinearLayout>(R.id.header)?.background = toolbarShape

        // Toolbar title
        findViewById<TextView>(R.id.tvScreenTitle)
            ?.setTextColor(android.graphics.Color.parseColor(titleColor))

        // Toolbar icon buttons
        val iconTint = if (isDark)
            android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE) else null
        listOf(R.id.imback, R.id.imSort, R.id.imHome).forEach { id ->
            val v = findViewById<View?>(id)
            val btnShape = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 10f * dp
                setColor(android.graphics.Color.parseColor(btnBg))
                setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(btnBdr))
            }
            v?.background = btnShape
            (v as? ImageView)?.imageTintList = iconTint
        }

        // Tab layout
        tabLayout?.apply {
            setBackgroundColor(android.graphics.Color.parseColor(cardBg))
            setSelectedTabIndicatorColor(android.graphics.Color.parseColor(tabSelected))
            setTabTextColors(
                android.graphics.Color.parseColor(tabDefault),
                android.graphics.Color.parseColor(tabSelected)
            )
        }
    }

    private fun setupViewPager(viewPager: ViewPager) {
        val adapter = ViewPagerAdapter(supportFragmentManager)
        adapter.addFragment(TodoListFragment(), "Delayed")
        adapter.addFragment(TodoListCurrent(), "Today")
        adapter.addFragment(TodoListNext(), "Upcoming")
        viewPager.adapter = adapter
        pagerAdapter = adapter
    }

    internal inner class ViewPagerAdapter(manager: FragmentManager) :
        FragmentPagerAdapter(manager) {
        private val mFragmentList = ArrayList<Fragment>()
        private val mFragmentTitleList = ArrayList<String>()

        override fun getItem(position: Int): Fragment = mFragmentList[position]
        override fun getCount(): Int = mFragmentList.size

        fun addFragment(fragment: Fragment, title: String) {
            mFragmentList.add(fragment)
            mFragmentTitleList.add(title)
        }

        override fun getPageTitle(position: Int): CharSequence? = mFragmentTitleList[position]

        fun getFragmentAt(position: Int): Fragment? = mFragmentList.getOrNull(position)
    }

    fun selectTab(position: Int) {
        viewPager?.setCurrentItem(position)
    }

    private fun setRegViews() {
        findViewById<View>(R.id.imback)?.setOnClickListener(this)
        findViewById<View>(R.id.imHome)?.setOnClickListener(this)
        imSort = findViewById(R.id.imSort)
        imSort?.setOnClickListener(this)
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.imHome -> {
                startActivity(Intent(applicationContext, HomeActivity::class.java))
            }
            R.id.imback -> {
                onBackPressed()
            }
            R.id.imSort -> {
                Config.disableClick1(v)
                showStatusSortSheet()
            }
        }
    }

    // Bottom sheet (same style/pattern as the Defaulters List sort popup) letting the
    // user filter To Do List items by call/visit status across all three tabs.
    private fun showStatusSortSheet() {
        try {
            val layout1 = layoutInflater.inflate(R.layout.todo_status_sort_popup, null)

            val checkboxAll = layout1.findViewById<CheckBox>(R.id.checkbox_statusAll)
            val checkboxAttended = layout1.findViewById<CheckBox>(R.id.checkbox_statusAttended)
            val checkboxSiteVisited = layout1.findViewById<CheckBox>(R.id.checkbox_statusSiteVisited)
            val checkboxNotAttended = layout1.findViewById<CheckBox>(R.id.checkbox_statusNotAttended)
            val checkboxNotConnected = layout1.findViewById<CheckBox>(R.id.checkbox_statusNotConnected)
            val btnApply = layout1.findViewById<Button>(R.id.btnApplyStatusSort)

            val checkboxes = listOf(
                checkboxAll, checkboxAttended, checkboxSiteVisited, checkboxNotAttended, checkboxNotConnected
            )
            val values = listOf(null, "attended", "sitevisited", "notattended", "notconnected")

            val selectedIndex = values.indexOf(currentStatusFilter).let { if (it < 0) 0 else it }
            checkboxes.forEachIndexed { i, cb -> cb.isChecked = (i == selectedIndex) }

            checkboxes.forEachIndexed { index, cb ->
                cb.setOnClickListener {
                    checkboxes.forEachIndexed { i, c -> c.isChecked = (i == index) }
                }
            }

            val sheetSort = BottomSheetDialog(this, R.style.CompactBottomSheetDialog)
            sheetSort.setContentView(layout1)

            btnApply.setOnClickListener {
                val selected = checkboxes.indexOfFirst { it.isChecked }.let { if (it < 0) 0 else it }
                currentStatusFilter = values[selected]
                applyStatusFilterToFragments(currentStatusFilter)
                sheetSort.dismiss()
            }

            PopupThemeHelper.applySortPopup(layout1, ThemeManager.isDarkMode(this))
            layout1.findViewById<ImageView>(R.id.ivClose)?.setOnClickListener { sheetSort.dismiss() }
            sheetSort.show()
        } catch (e: Exception) {
            Log.e(TAG, "showStatusSortSheet error ${e.message}")
        }
    }

    private fun applyStatusFilterToFragments(filter: String?) {
        for (i in 0..2) {
            when (val frag = pagerAdapter?.getFragmentAt(i)) {
                is TodoListFragment -> frag.applyStatusFilter(filter)
                is TodoListCurrent -> frag.applyStatusFilter(filter)
                is TodoListNext -> frag.applyStatusFilter(filter)
            }
        }
    }

    override fun onRestart() {
        super.onRestart()
        Log.e(TAG, "onRestart")
        viewPager = findViewById(R.id.viewpager)
        setupViewPager(viewPager!!)
        tabLayout = findViewById(R.id.tabs)
        tabLayout!!.setupWithViewPager(viewPager)
        setupTabResetListener()
        applyColorTheme()
        setRegViews()
        viewPager!!.currentItem = intent.getIntExtra("tabIndex", 1)
    }
}

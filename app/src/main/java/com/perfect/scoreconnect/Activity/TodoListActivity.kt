package com.perfect.scoreconnect.Activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.session.BaseActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.google.android.material.tabs.TabLayout
import com.perfect.scoreconnect.Fragment.TodoListNext
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.R
import java.util.*

class TodoListActivity : BaseActivity(), View.OnClickListener {

    val TAG: String = "TodoListActivity"
    private var tabLayout: TabLayout? = null
    private var viewPager: ViewPager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_todo_list)

        viewPager = findViewById(R.id.viewpager)
        setupViewPager(viewPager!!)

        tabLayout = findViewById(R.id.tabs)
        tabLayout!!.setupWithViewPager(viewPager)

        applyColorTheme()   // called AFTER tabLayout is initialised
        setRegViews()
        viewPager!!.currentItem = 1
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
        listOf(R.id.imback, R.id.imHome).forEach { id ->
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
        adapter.addFragment(TodoListFragment(), "Previous")
        adapter.addFragment(TodoListCurrent(), "Current")
        adapter.addFragment(TodoListNext(), "Future")
        viewPager.adapter = adapter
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
    }

    fun selectTab(position: Int) {
        viewPager?.setCurrentItem(position)
    }

    private fun setRegViews() {
        findViewById<View>(R.id.imback)?.setOnClickListener(this)
        findViewById<View>(R.id.imHome)?.setOnClickListener(this)
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.imHome -> {
                startActivity(Intent(applicationContext, HomeActivity::class.java))
            }
            R.id.imback -> {
                onBackPressed()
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
        applyColorTheme()
        setRegViews()
        viewPager!!.currentItem = 1
    }
}

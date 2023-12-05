package com.perfect.scoreconnect.Activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import com.google.android.material.tabs.TabLayout
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.core.content.ContextCompat
import androidx.viewpager.widget.ViewPager
import androidx.appcompat.app.AppCompatActivity
import android.util.Log
import android.view.View
import android.view.WindowManager
import com.perfect.scoreconnect.Fragment.TodoListNext
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_todo_list.imHome
import kotlinx.android.synthetic.main.activity_todo_list.imback
import java.util.*

class TodoListActivity : AppCompatActivity()  , View.OnClickListener {
    val TAG: String="TodoListActivity"
    private var tabLayout: TabLayout? = null
    private var viewPager: ViewPager? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_todo_list)



        Log.e(TAG,"Strt    36   ")
        viewPager = findViewById(R.id.viewpager) as ViewPager
        setupViewPager(viewPager!!)

        tabLayout = findViewById(R.id.tabs) as TabLayout
        tabLayout!!.setupWithViewPager(viewPager)
        setRegViews()
        viewPager!!.currentItem = 1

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

        override fun getItem(position: Int): Fragment {
            return mFragmentList[position]
        }

        override fun getCount(): Int {
            return mFragmentList.size
        }

        fun addFragment(fragment: Fragment, title: String) {
            mFragmentList.add(fragment)
            mFragmentTitleList.add(title)
        }

        override fun getPageTitle(position: Int): CharSequence? {
            return mFragmentTitleList[position]
        }

//        override fun getItemPosition(`object`: Any): Int {
//            return super.getItemPosition(`object`)
//
//        }
    }

    fun selectTab(position: Int) {
        viewPager?.setCurrentItem(position)
    }



    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
    }

    override fun onClick(v: View) {
        when(v.id){

            R.id.imHome->{
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
            R.id.imback->{
                onBackPressed()
            }

        }
    }

    override fun onRestart() {
        super.onRestart()
        Log.e(TAG, "onRestart   1302")
        viewPager = findViewById(R.id.viewpager) as ViewPager
        setupViewPager(viewPager!!)

        tabLayout = findViewById(R.id.tabs) as TabLayout
        tabLayout!!.setupWithViewPager(viewPager)
        setRegViews()
        viewPager!!.currentItem = 1
    }


}

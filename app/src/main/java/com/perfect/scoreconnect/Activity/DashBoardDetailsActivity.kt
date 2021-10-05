package com.perfect.scoreconnect.Activity

import android.content.Intent
import android.os.Bundle
import android.support.design.widget.TabLayout
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter
import android.support.v4.view.ViewPager
import android.support.v7.app.AppCompatActivity
import android.util.Log
import android.view.View
import android.view.WindowManager
import com.perfect.scoreconnect.Fragment.CallAttendedFragment
import com.perfect.scoreconnect.Fragment.DemandListFragment
import com.perfect.scoreconnect.Fragment.LoanApplicationFragment
import com.perfect.scoreconnect.Fragment.SiteVisitingFragment
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_dash_board_details.*
import java.util.*

class DashBoardDetailsActivity : AppCompatActivity(), View.OnClickListener  {

    val TAG: String ="DashBoardDetailsActivity"
    private var tabLayout: TabLayout? = null
    private var viewPager: ViewPager? = null
    var strfromdate: String?=""
    var strtodate: String?=""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_dash_board_details)

        strfromdate = intent.getStringExtra("strfromdate")
        strtodate = intent.getStringExtra("strtodate")

        viewPager = findViewById(R.id.viewpager) as ViewPager
        setupViewPager(viewPager!!)
        tabLayout = findViewById(R.id.tabs) as TabLayout
        tabLayout!!.setupWithViewPager(viewPager)
        tabLayout!!.tabMode=TabLayout.MODE_SCROLLABLE
        setRegViews()
        viewPager!!.currentItem = 0


      //  Log.e(TAG,"strfromdate   "+strfromdate)

    }

    private fun setupViewPager(viewPager: ViewPager) {

        val adapter = ViewPagerAdapter(supportFragmentManager)
        adapter.addFragment(CallAttendedFragment(), "Call Status")
        adapter.addFragment(SiteVisitingFragment(), "Site Visiting")
        adapter.addFragment(LoanApplicationFragment(), "Site Verification")
        adapter.addFragment(DemandListFragment(), "Demand List")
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
            val bundle = Bundle()
            bundle.putString("strfromdate",strfromdate)
            bundle.putString("strtodate",strtodate)
            fragment.arguments =bundle
        }

        override fun getPageTitle(position: Int): CharSequence? {

            return mFragmentTitleList[position]
        }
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
}
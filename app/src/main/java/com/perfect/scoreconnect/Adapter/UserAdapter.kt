package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.Model.UserModel
import com.perfect.scoreconnect.Model.UserlistModel
import com.perfect.scoreconnect.R

import java.util.ArrayList

class UserAdapter(internal var mContext: Context, private val arraylist: ArrayList<UserlistModel>) :
	BaseAdapter() {
	internal var inflater: LayoutInflater

	init {
		inflater = LayoutInflater.from(mContext)
	}

	inner class ViewHolder {
		internal var tvAreaName: TextView? = null
		internal var tvBranchName: TextView? = null
		internal var tvRole: TextView? = null
		internal var tv_labelbranch: TextView? = null
		internal var tv_labeldot: TextView? = null
		internal var ll_role: LinearLayout? = null
		internal var ll_branch: LinearLayout? = null

	}

	override fun getCount(): Int {
		return arraylist.size
	}

	override fun getItem(position: Int): UserlistModel {
		return arraylist[position]
	}

	override fun getItemId(position: Int): Long {
		return position.toLong()
	}

	override fun getView(position: Int, view: View?, parent: ViewGroup): View {
		var view = view
		val holder: ViewHolder
		if (view == null) {
			holder = ViewHolder()
			view = inflater.inflate(R.layout.userlist, null)
			holder.tvAreaName = view!!.findViewById<View>(R.id.tvAreaName) as TextView
			holder.tvBranchName = view!!.findViewById<View>(R.id.tvBranchName) as TextView
			holder.tv_labelbranch = view!!.findViewById<View>(R.id.tv_labelbranch) as TextView
			holder.tv_labeldot = view!!.findViewById<View>(R.id.tv_labeldot) as TextView
			holder.tvRole = view!!.findViewById<View>(R.id.tvRole) as TextView
			holder.ll_role = view!!.findViewById<View>(R.id.ll_role) as LinearLayout
			holder.ll_branch = view!!.findViewById<View>(R.id.ll_branch) as LinearLayout

			view.tag = holder
		} else {
			holder = view.tag as ViewHolder
		}



		/*if (arraylist[position].UsrPower.equals("") || arraylist[position].UsrPower == null){
			holder.tvAreaName!!.text = arraylist[position].UserName
			holder.tvRole!!.visibility  = View.GONE
			holder.tv_labelbranch!!.visibility  = View.GONE
			holder.tv_labeldot!!.visibility  = View.GONE
			holder.ll_role!!.visibility  = View.GONE
			holder.tvBranchName!!.text = arraylist[position].Branch
		}else{
			holder.tvAreaName!!.text = arraylist[position].UserName
			holder.tvRole!!.text = arraylist[position].UsrPower
			holder.tvBranchName!!.text =arraylist[position].Branch
		}*/


		if (arraylist[position].User_ID?.trim() == "0") {
			holder.tvAreaName!!.text = arraylist[position].UserName
			holder.tvRole!!.visibility = View.GONE
			holder.tv_labelbranch!!.visibility = View.GONE
			holder.tv_labeldot!!.visibility = View.GONE
			holder.ll_role!!.visibility = View.GONE
			holder.tvBranchName!!.visibility = View.GONE



		} else {
			holder.tvAreaName!!.text = arraylist[position].UserName
			holder.tvRole!!.text = arraylist[position].UsrPower
			holder.tvBranchName!!.text = arraylist[position].Branch
			holder.tvRole!!.visibility = View.VISIBLE
			holder.tv_labelbranch!!.visibility = View.VISIBLE
			holder.tv_labeldot!!.visibility = View.VISIBLE
			holder.ll_role!!.visibility = View.VISIBLE
			holder.tvBranchName!!.visibility = View.VISIBLE


		}



		return view
	}

}
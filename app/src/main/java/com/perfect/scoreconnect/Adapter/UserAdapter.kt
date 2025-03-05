package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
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
			view.tag = holder
		} else {
			holder = view.tag as ViewHolder
		}

		if (arraylist[position].UsrPower.equals("") || arraylist[position].UsrPower == null){
			holder.tvAreaName!!.text = arraylist[position].UserName
		}else{
			holder.tvAreaName!!.text = arraylist[position].UserName +"  -  "+arraylist[position].UsrPower
		}

		holder.tvBranchName!!.text = arraylist[position].Branch
		return view
	}

}
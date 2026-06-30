package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.widget.CompoundButtonCompat
import androidx.recyclerview.widget.RecyclerView
import de.hdodenhof.circleimageview.CircleImageView
import com.perfect.scoreconnect.Model.UserList
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONObject

class UserListViewAdapter(
    val mContext: Context,
    val userList: JSONArray,
    val userDataList: UserList,
    val isDark: Boolean = false
) : RecyclerView.Adapter<UserListViewAdapter.ViewHolder>() {

    val jsonData = JSONObject()
    val jsArray = JSONArray()
    var lstChk = java.util.ArrayList<String>()
    internal var jsonObject: JSONObject? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(mContext).inflate(R.layout.list_layout, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        try {
            jsonObject = userList.getJSONObject(position)
            holder.textViewName.text = jsonObject!!.getString("UserName")
            holder.txtUserPower.text = jsonObject!!.getString("UsrPower")
            holder.checkboxUser.setTag(position)
            holder.checkboxUser.setOnCheckedChangeListener { _, isChecked ->
                Log.e("UserListViewAdapter", "Click")
                jsonObject = userList.getJSONObject(position)
                if (isChecked) {
                    lstChk.add(jsonObject!!.getString("User_ID"))
                } else {
                    lstChk.remove(jsonObject!!.getString("User_ID"))
                }
                userDataList.setUserList(lstChk)
            }

            // Apply dark / light theme
            if (isDark) {
                holder.lnLayout?.setBackgroundColor(Color.parseColor("#0D1B2E"))
                holder.cardView?.setCardBackgroundColor(Color.parseColor("#142233"))
                holder.textViewName.setTextColor(Color.parseColor("#E8EDF5"))
                holder.txtUserPower.setTextColor(Color.parseColor("#6B84A0"))
                holder.profileImage?.setBorderColor(Color.parseColor("#2A4060"))
                holder.profileImage?.setColorFilter(Color.parseColor("#7BB3F0"))
                CompoundButtonCompat.setButtonTintList(
                    holder.checkboxUser,
                    ColorStateList(
                        arrayOf(
                            intArrayOf(android.R.attr.state_checked),
                            intArrayOf(-android.R.attr.state_checked)
                        ),
                        intArrayOf(
                            Color.parseColor("#7BB3F0"),  // checked — bright blue
                            Color.parseColor("#4A5E6D")   // unchecked — muted grey-blue
                        )
                    )
                )
            } else {
                holder.lnLayout?.setBackgroundColor(Color.WHITE)
                holder.cardView?.setCardBackgroundColor(Color.WHITE)
                holder.textViewName.setTextColor(Color.parseColor("#1F2933"))
                holder.txtUserPower.setTextColor(Color.parseColor("#6B7280"))
                holder.profileImage?.setBorderColor(Color.parseColor("#5D5C5C"))
                holder.profileImage?.clearColorFilter()
                CompoundButtonCompat.setButtonTintList(
                    holder.checkboxUser,
                    ColorStateList(
                        arrayOf(
                            intArrayOf(android.R.attr.state_checked),
                            intArrayOf(-android.R.attr.state_checked)
                        ),
                        intArrayOf(
                            Color.parseColor("#1976D2"),  // checked — standard blue
                            Color.parseColor("#9AA3AE")   // unchecked — light grey
                        )
                    )
                )
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun getItemCount(): Int = userList.length()

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val lnLayout: LinearLayout? = itemView.findViewById(R.id.lnLayout)
        val cardView: CardView? = lnLayout?.getChildAt(0) as? CardView
        val textViewName: TextView = itemView.findViewById(R.id.txtUser)
        val checkboxUser: CheckBox = itemView.findViewById(R.id.chUser)
        val txtUserPower: TextView = itemView.findViewById(R.id.txtUserPower)
        val profileImage: CircleImageView? = itemView.findViewById(R.id.profile_image)
    }
}

package com.perfect.scoreconnect.Adapter

import android.content.ContentValues
import android.content.Context
import android.provider.CalendarContract
import android.support.v7.widget.CardView
import android.support.v7.widget.RecyclerView
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.CompoundButton
import android.widget.TextView
import android.widget.Toast
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.UserList
import com.perfect.scoreconnect.Model.UserDetailsListItem
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONObject
import kotlin.collections.ArrayList

public class UserListViewAdapter( val mContext:Context,val userList:JSONArray,val userDataList:UserList) : RecyclerView.Adapter<UserListViewAdapter.ViewHolder>() {

    var UserData:UserList?=null
    val jsonData = JSONObject()
    val jsArray = JSONArray()
    var lstChk = java.util.ArrayList<String>()
    internal var jsonObject: JSONObject? = null
    //this method is returning the view for each item in the list
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(mContext).inflate(R.layout.list_layout, parent, false)
        return ViewHolder(v)
    }

    //this method is binding the data on the list
    override fun onBindViewHolder(holder:ViewHolder, position: Int) {
        //holder.bindItems(mContext,userList[position],userDataList)


        try {
            jsonObject = userList.getJSONObject(position)
            holder.textViewName.text = jsonObject!!.getString("UserName")
            holder.checkboxUser.setTag(position)
            holder.checkboxUser.setOnCheckedChangeListener{ buttonView, isChecked ->
                Log.e("HHHHHHHHHH","Cloick")
                if (isChecked) {
                    jsonObject = userList.getJSONObject(position)
                    lstChk.add(jsonObject!!.getString("User_ID"))
                    userDataList.setUserList(lstChk)
                }else{
                    jsonObject = userList.getJSONObject(position)
                    lstChk.remove(jsonObject!!.getString("User_ID"))
                    userDataList.setUserList(lstChk)

                }
            }




        }catch (e:Exception){
            e.printStackTrace()
        }



    }

    //this method is giving the size of the list
    override fun getItemCount(): Int {
        return userList.length()
    }

    //the class is hodling the list view
    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        internal  var textViewName:TextView = itemView.findViewById(R.id.txtUser)
        internal var checkboxUser:CheckBox = itemView.findViewById(R.id.chUser)
       // internal var cardItem: CardView = itemView.findViewById(R.id.crdItem)


    }



}
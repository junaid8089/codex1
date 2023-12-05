package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.content.Intent
import android.opengl.Visibility
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.Activity.GDSDetailsActivity
import com.perfect.scoreconnect.Activity.LoanDetailsActivity
import com.perfect.scoreconnect.Model.AccounttypeModel
import com.perfect.scoreconnect.Model.Share
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.ArrayList

class PledgelistAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
        RecyclerView.Adapter<RecyclerView.ViewHolder>()  {
    var jsonObject: JSONObject? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):  RecyclerView.ViewHolder {
        /*val view = LayoutInflater.from(parent.context).inflate(R.layout.recyclerview_share, parent, false)
        return MyViewHolder(view)*/

        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
                R.layout.pledge_list, parent, false
        )
        vh = MainViewHolder(v)
        return vh

    }



    override fun getItemCount(): Int {
        return jsonArray.length()
    }

    private inner class MainViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        internal val txtv_Submodule1: TextView
        internal val txtv_acccod1: TextView
        internal var txtv_pldgd1: TextView? = null
        internal var txtv_Acntno: TextView? = null
        internal var txtv_branch: TextView? = null
        internal var txtv_cusno: TextView? = null
        internal var txtv_Custname: TextView? = null
        internal var txtv_scheme: TextView? = null
        internal var txtv_memberno: TextView? = null
        internal  val lnLayout: LinearLayout


        init {

            txtv_Submodule1 = view.findViewById<View>(R.id.txtv_Submodule1) as TextView
            txtv_acccod1 = view.findViewById<View>(R.id.txtv_acccod1) as TextView
            txtv_pldgd1 = view.findViewById<View>(R.id.txtv_pldgd1) as TextView

            txtv_Custname=view.findViewById<View>(R.id.txtv_Custname) as TextView
            txtv_Acntno =view.findViewById<View>(R.id.txtv_Acntno) as TextView
            txtv_branch=view.findViewById<View>(R.id.txtv_branch) as TextView
            txtv_cusno=view.findViewById<View>(R.id.txtv_cusno) as TextView
            txtv_scheme=view.findViewById<View>(R.id.txtv_scheme) as TextView
            txtv_memberno=view.findViewById<View>(R.id.txtv_memberno) as TextView




            lnLayout = view.findViewById<View>(R.id.lnLayout) as LinearLayout
        }
    }

    /*  init {
          var context = context
          modelList = modelList
          context = context
          this.Jarray = Jarray
      }*/

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            Log.i("Array",jsonObject.toString())
            if (holder is PledgelistAdapter.MainViewHolder) {
                //   if (jsonObject!!.getString("IsShareAc") == "1") {

                holder.txtv_Submodule1.text =jsonObject!!.getString("secSubmodule")
                holder.txtv_acccod1.text = "Account code : "+jsonObject!!.getString("AccountCodeSec")
                holder.txtv_pldgd1!!.text = "Pledged :  "+jsonObject!!.getString("Pledged")


                holder.txtv_pldgd1!!.visibility=View.GONE
                holder.txtv_acccod1!!.visibility=View.GONE

                holder.txtv_Custname!!.text = "CustomerName :  "+jsonObject!!.getString("secCusName")
                holder.txtv_Acntno!!.text = "A/C No :  "+jsonObject!!.getString("secAccNo")
                holder.txtv_branch!!.text = "Branch :  "+jsonObject!!.getString("secBranch")
                holder.txtv_cusno!!.text = "Customer No :  "+jsonObject!!.getString("secCusno")
                holder.txtv_scheme!!.text = "Scheme :  "+jsonObject!!.getString("TypeShortName")
                holder.txtv_memberno!!.text = "Member Number :  "+jsonObject!!.getString("MemberNumebr")






//                var submod = holder.txtv_Submodule1.text.toString()
//                var accod = holder.txtv_acccod1.text.toString()
//                var pldg = holder.txtv_pldgd1!!.text.toString()

                holder.lnLayout.setTag(position)
                holder.lnLayout.setOnClickListener(View.OnClickListener {
                    try {

                        var jsonObject1 = jsonArray.getJSONObject(position)
                        var submod =jsonObject1!!.getString("secSubmodule")
                        var accod = jsonObject1!!.getString("AccountCodeSec")
                        var pldg = jsonObject1!!.getString("Pledged")

                        jsonObject = jsonArray.getJSONObject(position)
                        val i = Intent(context, GDSDetailsActivity::class.java)
                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        if(submod.equals(""))
                        {
                            i.putExtra("SubModule","0")
                            i.putExtra("Accod",accod)
                            i.putExtra("Pledge",pldg )

                        }
                        else if(accod.equals(""))
                        {
                            i.putExtra("SubModule",submod)
                            i.putExtra("Accod","0")
                            i.putExtra("Pledge",pldg )

                        }
                        else if(pldg.equals(""))
                        {
                            i.putExtra("SubModule",submod)
                            i.putExtra("Accod",accod)
                            i.putExtra("Pledge","0" )
                        }
                        else
                        {
                            i.putExtra("SubModule",submod)
                            i.putExtra("Accod",accod)
                            i.putExtra("Pledge",pldg )
                        }



                        context.startActivity(i)

//                        val i = Intent(context, HomeActivity::class.java)
//                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                        context.startActivity(i)
                        //(context as Activity).finish()
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                })

            }

        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }
}
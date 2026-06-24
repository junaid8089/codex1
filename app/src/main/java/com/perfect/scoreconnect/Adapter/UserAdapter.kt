package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import com.perfect.scoreconnect.Model.UserlistModel
import com.perfect.scoreconnect.R

import java.util.ArrayList

class UserAdapter(
    internal var mContext: Context,
    private val arraylist: ArrayList<UserlistModel>,
    var isDark: Boolean = false
) : BaseAdapter() {

    internal var inflater: LayoutInflater = LayoutInflater.from(mContext)
    var selectedUserId: String? = null

    inner class ViewHolder {
        internal var card: CardView? = null
        internal var tvAreaName: TextView? = null
        internal var tvRoleBranch: TextView? = null
        internal var ivTick: ImageView? = null
    }

    override fun getCount(): Int = arraylist.size
    override fun getItem(position: Int): UserlistModel = arraylist[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, view: View?, parent: ViewGroup): View {
        var view = view
        val holder: ViewHolder
        if (view == null) {
            holder = ViewHolder()
            view = inflater.inflate(R.layout.userlist, null)
            holder.card        = view!!.findViewById(R.id.card_user_item)
            holder.tvAreaName  = view!!.findViewById(R.id.tvAreaName)
            holder.tvRoleBranch = view!!.findViewById(R.id.tvRoleBranch)
            holder.ivTick      = view!!.findViewById(R.id.iv_assignee_tick)
            view.tag = holder
        } else {
            holder = view.tag as ViewHolder
        }

        // Theme colours
        val cardBg        = if (isDark) "#182B3C" else "#FFFFFF"
        val textColor     = if (isDark) "#D9EAF5" else "#17212B"
        val subtitleColor = if (isDark) "#6A95B5" else "#687483"

        holder.card?.setCardBackgroundColor(Color.parseColor(cardBg))
        holder.tvAreaName?.setTextColor(Color.parseColor(textColor))

        val item = arraylist[position]
        holder.tvAreaName?.text = item.UserName

        // Subtitle: "Role, Branch"
        if (item.User_ID?.trim() == "0") {
            holder.tvRoleBranch?.visibility = View.GONE
        } else {
            val role   = item.UsrPower?.trim().orEmpty()
            val branch = item.Branch?.trim().orEmpty()
            val subtitle = listOf(role, branch).filter { it.isNotEmpty() }.joinToString(", ")
            if (subtitle.isNotEmpty()) {
                holder.tvRoleBranch?.text = subtitle
                holder.tvRoleBranch?.setTextColor(Color.parseColor(subtitleColor))
                holder.tvRoleBranch?.visibility = View.VISIBLE
            } else {
                holder.tvRoleBranch?.visibility = View.GONE
            }
        }

        // Tick for selected item
        val isSelected = !selectedUserId.isNullOrEmpty() && item.User_ID == selectedUserId
        holder.ivTick?.visibility = if (isSelected) View.VISIBLE else View.GONE

        return view
    }
}

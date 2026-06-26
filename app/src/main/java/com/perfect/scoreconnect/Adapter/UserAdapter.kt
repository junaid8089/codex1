package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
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
        internal var card: LinearLayout? = null
        internal var tvAvatar: TextView? = null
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
            holder.card         = view!!.findViewById(R.id.card_user_item)
            holder.tvAvatar     = view!!.findViewById(R.id.tvAvatar)
            holder.tvAreaName   = view!!.findViewById(R.id.tvAreaName)
            holder.tvRoleBranch = view!!.findViewById(R.id.tvRoleBranch)
            holder.ivTick       = view!!.findViewById(R.id.iv_assignee_tick)
            view.tag = holder
        } else {
            holder = view.tag as ViewHolder
        }

        val item = arraylist[position]
        val isSelected = !selectedUserId.isNullOrEmpty() && item.User_ID == selectedUserId
        val dp = mContext.resources.displayMetrics.density

        // Colours for dark / light mode
        val cardBgNormal   = if (isDark) "#1A2C3D" else "#F8FAFC"
        val cardBgSelected = if (isDark) "#0E2A45" else "#EAF3FF"
        val cardStrokeNorm = if (isDark) "#2E3A4E" else "#E8EDF5"
        val cardStrokeSel  = if (isDark) "#2563EB" else "#B3D1FF"
        val textColor      = if (isDark) "#D9EAF5" else "#17212B"
        val subtitleColor  = if (isDark) "#7EB8D4" else "#7B8FA6"
        val avatarBg       = if (isDark) "#0E2233" else "#E8F1FF"
        val avatarText     = if (isDark) "#6EC6F5" else "#075FE4"

        // Card background — highlight selected item
        holder.card?.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 10f * dp
            setColor(Color.parseColor(if (isSelected) cardBgSelected else cardBgNormal))
            setStroke((1f * dp).toInt(), Color.parseColor(if (isSelected) cardStrokeSel else cardStrokeNorm))
        }

        // Avatar initials
        val name = item.UserName?.trim().orEmpty()
        val initials = name.split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it[0].uppercaseChar().toString() }
            .ifEmpty { "?" }
        holder.tvAvatar?.text = initials
        holder.tvAvatar?.setTextColor(Color.parseColor(avatarText))
        holder.tvAvatar?.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor(avatarBg))
        }

        holder.tvAreaName?.text = name
        holder.tvAreaName?.setTextColor(Color.parseColor(textColor))

        // Subtitle: Role • Branch
        if (item.User_ID?.trim() == "0") {
            holder.tvRoleBranch?.visibility = View.GONE
        } else {
            val role   = item.UsrPower?.trim().orEmpty()
            val branch = item.Branch?.trim().orEmpty()
            val subtitle = listOf(role, branch).filter { it.isNotEmpty() }.joinToString(" • ")
            if (subtitle.isNotEmpty()) {
                holder.tvRoleBranch?.text = subtitle
                holder.tvRoleBranch?.setTextColor(Color.parseColor(subtitleColor))
                holder.tvRoleBranch?.visibility = View.VISIBLE
            } else {
                holder.tvRoleBranch?.visibility = View.GONE
            }
        }

        // Tick indicator for selected item
        holder.ivTick?.visibility = if (isSelected) View.VISIBLE else View.GONE

        return view
    }
}

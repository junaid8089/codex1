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
import com.perfect.scoreconnect.Model.BranchtypeModel
import com.perfect.scoreconnect.R

import java.util.ArrayList

class BranchtypeListAdapter(
    internal var mContext: Context,
    private val arraylist: ArrayList<BranchtypeModel>,
    private val isDark: Boolean = false
) : BaseAdapter() {

    internal var inflater: LayoutInflater = LayoutInflater.from(mContext)

    inner class ViewHolder {
        internal var card: LinearLayout? = null
        internal var tvAvatar: TextView? = null
        internal var tvAreaName: TextView? = null
        internal var tvRoleBranch: TextView? = null
        internal var ivTick: ImageView? = null
    }

    override fun getCount(): Int = arraylist.size
    override fun getItem(position: Int): BranchtypeModel = arraylist[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, view: View?, parent: ViewGroup): View {
        var view = view
        val holder: ViewHolder
        if (view == null) {
            holder = ViewHolder()
            view = inflater.inflate(R.layout.userlist, null)
            holder.card        = view!!.findViewById(R.id.card_user_item)
            holder.tvAvatar    = view.findViewById(R.id.tvAvatar)
            holder.tvAreaName  = view.findViewById(R.id.tvAreaName)
            holder.tvRoleBranch = view.findViewById(R.id.tvRoleBranch)
            holder.ivTick      = view.findViewById(R.id.iv_assignee_tick)
            view.tag = holder
        } else {
            holder = view.tag as ViewHolder
        }

        val item = arraylist[position]
        val dp = mContext.resources.displayMetrics.density

        // Colours matching UserAdapter dark/light palette
        val cardBg     = if (isDark) "#1A2C3D" else "#F8FAFC"
        val cardStroke = if (isDark) "#2E3A4E" else "#E8EDF5"
        val textColor  = if (isDark) "#D9EAF5" else "#17212B"
        val avatarBg   = if (isDark) "#0E2233" else "#E8F1FF"
        val avatarText = if (isDark) "#6EC6F5" else "#075FE4"

        // Branch name initials (up to 2 words)
        val name = item.BranchName?.trim().orEmpty()
        val initials = name.split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it[0].uppercaseChar().toString() }
            .ifEmpty { "?" }

        // Card background
        holder.card?.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 10f * dp
            setColor(Color.parseColor(cardBg))
            setStroke((1f * dp).toInt(), Color.parseColor(cardStroke))
        }

        // Avatar circle
        holder.tvAvatar?.text = initials
        holder.tvAvatar?.setTextColor(Color.parseColor(avatarText))
        holder.tvAvatar?.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor(avatarBg))
        }

        // Branch name
        holder.tvAreaName?.text = name
        holder.tvAreaName?.setTextColor(Color.parseColor(textColor))

        // No subtitle needed for branch items
        holder.tvRoleBranch?.visibility = View.GONE

        // No selection tick needed for branch list
        holder.ivTick?.visibility = View.GONE

        return view
    }
}

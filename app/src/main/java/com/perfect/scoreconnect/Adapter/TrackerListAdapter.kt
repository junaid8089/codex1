package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import com.perfect.scoreconnect.R
import org.json.JSONArray

/**
 * Renders the "Tracker" tab list in Account Details as expandable Head Office cards,
 * matching the reference design: status pill + chevron header, and an expandable
 * details section (Name/Loan type, Loan Account/Loan Amount, Date/Period/Due date,
 * Closed On/Principal Due, Court Action, On Time Settlement, Loan Purpose).
 *
 * Reuses the same JSON fields returned by apiService.getLoanHistoryDetails() that
 * LoanHistoryTrackingActivity's adapters already consume.
 *
 * This is a plain view-binder (not a RecyclerView.Adapter): the list lives inside
 * the Account Details page's own ScrollView and is typically small, so every item
 * is inflated directly into a container LinearLayout up front. This sidesteps the
 * RecyclerView-in-ScrollView wrap_content/nested-scroll measurement quirks that were
 * causing items to be clipped or hidden when a card's expanded height changed.
 */
class TrackerListAdapter(
    private val context: Context,
    private val jsonArray: JSONArray,
    private val isDark: Boolean
) {

    // Accordion behavior: only one card can be expanded at a time.
    // All items start collapsed; a card only expands when its header is tapped.
    private var expandedPosition: Int? = null
    private val itemHolders = mutableListOf<TrackerViewHolder>()

    /** Clears [container] and inflates + binds one card per item in [jsonArray]. */
    fun render(container: LinearLayout) {
        container.removeAllViews()
        itemHolders.clear()

        val inflater = LayoutInflater.from(context)
        for (position in 0 until jsonArray.length()) {
            val itemView = inflater.inflate(R.layout.item_tracker_card, container, false)
            val holder = TrackerViewHolder(itemView)
            itemHolders.add(holder)
            container.addView(itemView)
            bind(holder, position)
        }
    }

    private fun bind(holder: TrackerViewHolder, position: Int) {
        val obj = jsonArray.optJSONObject(position) ?: return
        val dp = context.resources.displayMetrics.density

        val cardBg     = Color.parseColor(if (isDark) "#15263D" else "#FFFFFF")
        val headerTxt  = Color.parseColor(if (isDark) "#FFFFFF" else "#1F2933")
        val mutedTxt   = Color.parseColor(if (isDark) "#9FB3C8" else "#6B7280")
        val valueTxt   = Color.parseColor(if (isDark) "#E8EEF5" else "#1F2933")
        val dividerCol = Color.parseColor(if (isDark) "#24405F" else "#EEF2F7")
        val greenBg    = Color.parseColor(if (isDark) "#123A2A" else "#E7F6EE")
        val greenTxt   = Color.parseColor(if (isDark) "#66E29B" else "#146543")
        val redBg      = Color.parseColor(if (isDark) "#3A1414" else "#FDD9D6")
        val redTxt     = Color.parseColor(if (isDark) "#FF7A7A" else "#C62828")

        holder.cardView.setCardBackgroundColor(cardBg)
        holder.tvBranch.setTextColor(headerTxt)

        val isExpanded = expandedPosition == position
        holder.chevron.rotation = if (isExpanded) 180f else 0f
        holder.details.visibility = if (isExpanded) View.VISIBLE else View.GONE

        fun pill(bg: Int): GradientDrawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 20f * dp
            setColor(bg)
        }

        val closedDate = obj.optString("ClosedDate")
        val courtExpense = obj.optString("CourtExpense")
        val isClosed = closedDate.isNotEmpty()

        holder.tvBranch.text = obj.optString("Branch")
        holder.statusPill.text = if (isClosed) "Closed" else "Active"
        holder.statusPill.setTextColor(if (isClosed) redTxt else greenTxt)
        holder.statusPill.background = pill(if (isClosed) redBg else greenBg)

        holder.tvName.text = obj.optString("Loanee")
        holder.tvName.setTextColor(valueTxt)
        holder.tvLoanType.text = obj.optString("LoanType")
        holder.tvLoanType.setTextColor(valueTxt)
        holder.tvLoanAccount.text = obj.optString("LoanNumber")
        holder.tvLoanAccount.setTextColor(valueTxt)

        val loanAmount = obj.optString("LoanAmount")
        holder.tvLoanAmount.text = "₹" + commaSeparate(loanAmount)
        holder.tvLoanAmount.setTextColor(valueTxt)

        holder.tvDate.text = obj.optString("Date")
        holder.tvDate.setTextColor(valueTxt)
        holder.tvPeriod.text = obj.optString("period")
        holder.tvPeriod.setTextColor(valueTxt)
        holder.tvDueDate.text = obj.optString("DueDate")
        holder.tvDueDate.setTextColor(valueTxt)

        if (isClosed) {
            holder.closedRow.visibility = View.VISIBLE
            holder.tvClosedOn.text = closedDate
            holder.tvClosedOn.setTextColor(valueTxt)
            holder.tvPrincipalDue.text = "₹" + commaSeparate(loanAmount)
            holder.tvPrincipalDue.setTextColor(valueTxt)
        } else {
            holder.closedRow.visibility = View.GONE
        }

        holder.tvCourtActionLabel.setTextColor(headerTxt)
        holder.tvCourtAction.text = if (courtExpense.isNotEmpty()) "Yes" else "No"
        holder.tvCourtAction.setTextColor(if (courtExpense.isNotEmpty()) redTxt else mutedTxt)

        holder.tvOnTimeLabel.setTextColor(headerTxt)
        val oneTime = obj.optString("OneTimeSettlement")
        holder.tvOnTime.text = if (oneTime == "True") "Yes" else "No"
        holder.tvOnTime.setTextColor(if (oneTime == "True") greenTxt else mutedTxt)

        holder.tvLoanPurpose.text = "Loan Purpose: " + obj.optString("LoanPurpose")
        holder.tvLoanPurpose.setTextColor(mutedTxt)

        listOf(holder.divider1, holder.divider2, holder.divider3).forEach { it.setBackgroundColor(dividerCol) }

        listOf(
            holder.tvNameLabel, holder.tvLoanTypeLabel, holder.tvLoanAccountLabel, holder.tvLoanAmountLabel,
            holder.tvDateLabel, holder.tvPeriodLabel, holder.tvDueDateLabel,
            holder.tvClosedOnLabel, holder.tvPrincipalDueLabel
        ).forEach { it.setTextColor(mutedTxt) }

        holder.header.setOnClickListener {
            val previouslyExpanded = expandedPosition
            expandedPosition = if (previouslyExpanded == position) null else position

            // Directly flip visibility/chevron on the affected item views - no adapter
            // notify/recycling involved, so there is nothing to fall out of sync and
            // every other item in the (plain) container is always fully laid out.
            if (previouslyExpanded != null && previouslyExpanded != position) {
                itemHolders.getOrNull(previouslyExpanded)?.let { prev ->
                    prev.details.visibility = View.GONE
                    prev.chevron.rotation = 0f
                }
            }
            val nowExpanded = expandedPosition == position
            holder.details.visibility = if (nowExpanded) View.VISIBLE else View.GONE
            holder.chevron.rotation = if (nowExpanded) 180f else 0f

            // Scroll the expanded card fully into view (the list lives inside the
            // Account Details page's own ScrollView, so this brings the newly
            // revealed content on-screen without hiding any other items).
            if (nowExpanded) {
                holder.itemView.post {
                    holder.itemView.requestRectangleOnScreen(
                        android.graphics.Rect(0, 0, holder.itemView.width, holder.itemView.height),
                        false
                    )
                }
            }
        }
    }

    private fun commaSeparate(value: String): String {
        return try {
            val clean = value.replace(",", "")
            val longVal = clean.toLong()
            val formatter = java.text.DecimalFormat("#,##,##,##,###")
            formatter.format(longVal)
        } catch (e: Exception) {
            value
        }
    }

    class TrackerViewHolder(val itemView: View) {
        val cardView: CardView = itemView.findViewById(R.id.cardTrackerItem)
        val header: LinearLayout = itemView.findViewById(R.id.llTrackerHeader)
        val tvBranch: TextView = itemView.findViewById(R.id.tvTrackerBranch)
        val statusPill: TextView = itemView.findViewById(R.id.tvTrackerStatusPill)
        val chevron: ImageView = itemView.findViewById(R.id.ivTrackerChevron)
        val details: LinearLayout = itemView.findViewById(R.id.llTrackerDetails)
        val tvName: TextView = itemView.findViewById(R.id.tvTrackerName)
        val tvLoanType: TextView = itemView.findViewById(R.id.tvTrackerLoanType)
        val tvLoanAccount: TextView = itemView.findViewById(R.id.tvTrackerLoanAccount)
        val tvLoanAmount: TextView = itemView.findViewById(R.id.tvTrackerLoanAmount)
        val tvDate: TextView = itemView.findViewById(R.id.tvTrackerDate)
        val tvPeriod: TextView = itemView.findViewById(R.id.tvTrackerPeriod)
        val tvDueDate: TextView = itemView.findViewById(R.id.tvTrackerDueDate)
        val closedRow: LinearLayout = itemView.findViewById(R.id.llTrackerClosedRow)
        val tvClosedOn: TextView = itemView.findViewById(R.id.tvTrackerClosedOn)
        val tvPrincipalDue: TextView = itemView.findViewById(R.id.tvTrackerPrincipalDue)
        // Static field-caption labels (e.g. "Name", "Loan type"...) - kept theme-aware
        // via Kotlin since @color/loan_tab_text_inactive is a single fixed color that
        // otherwise has poor contrast against the dark-mode card background.
        val tvNameLabel: TextView = itemView.findViewById(R.id.tvTrackerNameLabel)
        val tvLoanTypeLabel: TextView = itemView.findViewById(R.id.tvTrackerLoanTypeLabel)
        val tvLoanAccountLabel: TextView = itemView.findViewById(R.id.tvTrackerLoanAccountLabel)
        val tvLoanAmountLabel: TextView = itemView.findViewById(R.id.tvTrackerLoanAmountLabel)
        val tvDateLabel: TextView = itemView.findViewById(R.id.tvTrackerDateLabel)
        val tvPeriodLabel: TextView = itemView.findViewById(R.id.tvTrackerPeriodLabel)
        val tvDueDateLabel: TextView = itemView.findViewById(R.id.tvTrackerDueDateLabel)
        val tvClosedOnLabel: TextView = itemView.findViewById(R.id.tvTrackerClosedOnLabel)
        val tvPrincipalDueLabel: TextView = itemView.findViewById(R.id.tvTrackerPrincipalDueLabel)
        val tvCourtActionLabel: TextView = itemView.findViewById(R.id.tvCourtActionLabel)
        val tvCourtAction: TextView = itemView.findViewById(R.id.tvTrackerCourtAction)
        val tvOnTimeLabel: TextView = itemView.findViewById(R.id.tvOnTimeSettlementLabel)
        val tvOnTime: TextView = itemView.findViewById(R.id.tvTrackerOnTimeSettlement)
        val tvLoanPurpose: TextView = itemView.findViewById(R.id.tvTrackerLoanPurpose)
        val divider1: View = itemView.findViewById(R.id.viewTrackerDivider1)
        val divider2: View = itemView.findViewById(R.id.viewTrackerDivider2)
        val divider3: View = itemView.findViewById(R.id.viewTrackerDivider3)
    }
}

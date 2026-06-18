import android.app.Dialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RadioButton
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.perfect.scoreconnect.R
import java.text.SimpleDateFormat
import java.util.*

class DateFilterBottomSheet(
    private val onDatesSelected: (startDate: String, endDate: String, mode: Int) -> Unit,
    private val initialMode: Int? = null,
    private val initialStartDate: String? = null,
    private val initialEndDate: String? = null
) : BottomSheetDialogFragment() {

    private lateinit var radioCurrentMonth: RadioButton
    private lateinit var radioLastMonth: RadioButton
    private lateinit var radioCustomDate: RadioButton
    private lateinit var tvCustomDateRange: TextView
    private lateinit var tvFromDate: TextView
    private lateinit var tvToDate: TextView
    private lateinit var tvError: TextView
    private lateinit var btnSubmit: Button
    private lateinit var btnCancel: Button

    private var selectMode: Int? = 0
    private var customStartDate: Long? = null
    private var customEndDate: Long? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.bottom_sheet_date_filter, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        radioCurrentMonth = view.findViewById(R.id.radioCurrentMonth)
        radioLastMonth = view.findViewById(R.id.radioLastMonth)
        radioCustomDate = view.findViewById(R.id.radioCustomDate)
        tvCustomDateRange = view.findViewById(R.id.tvCustomDateRange)
        tvError = view.findViewById(R.id.tvError)
        tvFromDate = view.findViewById(R.id.tvFromDate)
        tvToDate = view.findViewById(R.id.tvToDate)
        btnSubmit = view.findViewById(R.id.btnSubmit)
        btnCancel = view.findViewById(R.id.btnCancel)

        radioCustomDate.setOnCheckedChangeListener { _, isChecked ->
            selectMode = 3
            val visibility = if (isChecked) View.VISIBLE else View.GONE
            tvFromDate.visibility = visibility
            tvToDate.visibility = visibility
            hideError()
        }

        tvFromDate.setOnClickListener {
            hideError()
            val currentDate = Calendar.getInstance()
            val datePickerDialog = DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    customStartDate = Calendar.getInstance().apply {
                        set(year, month, dayOfMonth)
                    }.timeInMillis
                    tvFromDate.text = formatDate(customStartDate!!)
                },
                currentDate.get(Calendar.YEAR),
                currentDate.get(Calendar.MONTH),
                currentDate.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.datePicker.maxDate = currentDate.timeInMillis
            datePickerDialog.show()
        }

        tvToDate.setOnClickListener {
            hideError()
            val currentDate = Calendar.getInstance()
            val datePickerDialog = DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    customEndDate = Calendar.getInstance().apply {
                        set(year, month, dayOfMonth)
                    }.timeInMillis
                    tvToDate.text = formatDate(customEndDate!!)
                },
                currentDate.get(Calendar.YEAR),
                currentDate.get(Calendar.MONTH),
                currentDate.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.datePicker.maxDate = currentDate.timeInMillis
            datePickerDialog.show()
        }

        btnSubmit.setOnClickListener {
            hideError()
            when {
                radioCurrentMonth.isChecked -> {
                    selectMode = 1
                    val now = Calendar.getInstance()
                    val start = now.clone() as Calendar
                    start.set(Calendar.DAY_OF_MONTH, 1)
                    val startDate = formatDate(start.timeInMillis)
                    val endDate = formatDate(now.timeInMillis)
                    onDatesSelected(startDate, endDate, selectMode!!)
                    dismiss()
                }

                radioLastMonth.isChecked -> {
                    selectMode = 2
                    val now = Calendar.getInstance()
                    val start = now.clone() as Calendar
                    start.add(Calendar.MONTH, -1)
                    start.set(Calendar.DAY_OF_MONTH, 1)
                    val end = start.clone() as Calendar
                    end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH))
                    val startDate = formatDate(start.timeInMillis)
                    val endDate = formatDate(end.timeInMillis)
                    onDatesSelected(startDate, endDate, selectMode!!)
                    dismiss()
                }

                radioCustomDate.isChecked && customStartDate != null && customEndDate != null -> {
                    if (customStartDate!! > customEndDate!!) {
                        setError("Start date must be before end date")
                        return@setOnClickListener
                    }
                    val startDate = formatDate(customStartDate!!)
                    val endDate = formatDate(customEndDate!!)
                    onDatesSelected(startDate, endDate, selectMode!!)
                    dismiss()
                }

                else -> {
                    setError("Please select a date range")
                }
            }
        }

        btnCancel.setOnClickListener {
            dismiss()
        }

        // Handle restoration
        if (initialMode != null) {
            selectMode = initialMode
            when (initialMode) {
                1 -> radioCurrentMonth.isChecked = true
                2 -> radioLastMonth.isChecked = true
                3 -> {
                    radioCustomDate.isChecked = true
                    tvFromDate.visibility = View.VISIBLE
                    tvToDate.visibility = View.VISIBLE
                    if (!initialStartDate.isNullOrEmpty()) {
                        tvFromDate.text = initialStartDate
                        customStartDate = parseDate(initialStartDate)
                    }
                    if (!initialEndDate.isNullOrEmpty()) {
                        tvToDate.text = initialEndDate
                        customEndDate = parseDate(initialEndDate)
                    }
                }
            }
        }
    }

    private fun setError(error: String) {
        tvError.visibility = View.VISIBLE
        tvError.text = error
    }

    private fun hideError() {
        tvError.visibility = View.GONE
        tvError.text = ""
    }

    private fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    private fun parseDate(dateStr: String): Long {
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        return sdf.parse(dateStr)?.time ?: System.currentTimeMillis()
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.setCanceledOnTouchOutside(false)
        return dialog
    }
}

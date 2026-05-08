package com.example.budgetpro_fyp

import android.content.Context
import android.widget.TextView
import com.github.mikephil.charting.components.MarkerView
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.utils.MPPointF


class TransactionMarkerView(context: Context) :
    MarkerView(context, R.layout.marker_view) {

    private val textView: TextView = findViewById(R.id.marker_text)

    override fun refreshContent(e: Entry?, highlight: Highlight?) {

        val entry = e as? PieEntry ?: return
        val label = entry.label
        val count = entry.value.toInt()

        // total = sum of all slices
        val total = chartView?.data?.dataSets
            ?.flatMap { dataSet ->
                (0 until dataSet.entryCount).map { index ->
                    dataSet.getEntryForIndex(index).y
                }
            }
            ?.sum() ?: 0f
        val percent = if (total > 0) ((count / total) * 100).toInt() else 0

        textView.text = "$label ($percent%) $count Transaction"

        super.refreshContent(e, highlight)
    }

    override fun getOffset(): MPPointF {
        return MPPointF(-(width / 2f), -height.toFloat())
    }
}
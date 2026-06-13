package com.han.whoosh.ui

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.han.whoosh.R
import com.han.whoosh.data.model.ScheduleResponse
import java.text.NumberFormat
import java.util.Locale

class ScheduleAdapter(
    private val schedules: List<ScheduleResponse>,
    private val route: String,
    private val date: String,
    private val passengerCount: Int
) : RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder>() {

    class ScheduleViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtTrainName: TextView = view.findViewById(R.id.txt_train_name)
        val txtDepartureTime: TextView = view.findViewById(R.id.txt_departure_time)
        val txtDepartureDate: TextView = view.findViewById(R.id.txt_departure_date)
        val txtArrivalTime: TextView = view.findViewById(R.id.txt_arrival_time)
        val txtArrivalDate: TextView = view.findViewById(R.id.txt_arrival_date)
        val txtDuration: TextView = view.findViewById(R.id.txt_duration)
        val txtPrice: TextView = view.findViewById(R.id.txt_price)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScheduleViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_schedule, parent, false)
        return ScheduleViewHolder(view)
    }

    override fun onBindViewHolder(holder: ScheduleViewHolder, position: Int) {
        val schedule = schedules[position]
        holder.txtTrainName.text = schedule.trainName
        holder.txtDepartureTime.text = schedule.departureTime
        holder.txtDepartureDate.text = date
        holder.txtArrivalTime.text = schedule.arrivalTime
        holder.txtArrivalDate.text = date
        holder.txtDuration.text = schedule.duration

        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        holder.txtPrice.text = formatRupiah.format(schedule.price).replace(",00", "")

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, SeatSelectionActivity::class.java).apply {
                putExtra("EXTRA_ROUTE", route)
                putExtra("EXTRA_DATE", date)
                putExtra("EXTRA_SCHEDULE_ID", schedule.id)
                putExtra("EXTRA_TRAIN_NAME", schedule.trainName)
                putExtra("EXTRA_DEPARTURE_TIME", schedule.departureTime)
                putExtra("EXTRA_ARRIVAL_TIME", schedule.arrivalTime)
                putExtra("EXTRA_PRICE", schedule.price)
                putExtra("EXTRA_PASSENGER_COUNT", passengerCount)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = schedules.size
}

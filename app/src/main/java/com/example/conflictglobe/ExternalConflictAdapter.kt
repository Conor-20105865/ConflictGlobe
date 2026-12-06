package com.example.conflictglobe

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ExternalConflictAdapter(
    private var items: List<ExternalConflict>,
    private val onClick: (ExternalConflict) -> Unit
) : RecyclerView.Adapter<ExternalConflictAdapter.Holder>() {

    class Holder(view: View) : RecyclerView.ViewHolder(view) {

        val name: TextView =
            view.findViewById(R.id.externalConflictName)

        val location: TextView =
            view.findViewById(R.id.externalConflictLocation)

        val events: TextView =
            view.findViewById(R.id.externalConflictEvents)

        val date: TextView =
            view.findViewById(R.id.externalConflictDate)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): Holder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_external_conflict,
                parent,
                false
            )

        return Holder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(
        holder: Holder,
        position: Int
    ) {

        val conflict = items[position]

        holder.name.text = conflict.name

        holder.location.text =
            "${conflict.country} • ${conflict.region}"

        holder.events.text =
            "${conflict.eventCount} reported events"

        holder.date.text =
            "Latest recorded event: ${conflict.latestEventDate}"

        holder.itemView.setOnClickListener {
            onClick(conflict)
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun update(newItems: List<ExternalConflict>) {
        items = newItems
        notifyDataSetChanged()
    }
}

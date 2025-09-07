package com.example.jobthree_regictamadl4001098_locationsharingapp.ui.friends

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.jobthree_regictamadl4001098_locationsharingapp.R
import com.example.jobthree_regictamadl4001098_locationsharingapp.data.AppUser

class UserAdapter : RecyclerView.Adapter<UserAdapter.VH>() {
    private var items: List<AppUser> = emptyList()

    fun submit(newList: List<AppUser>) {
        items = newList
        notifyDataSetChanged()
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvEmail: TextView = view.findViewById(R.id.tvEmail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val u = items[position]
        holder.tvName.text = u.displayName ?: "(No name set)"
        holder.tvEmail.text = u.userEmail
    }

    override fun getItemCount(): Int = items.size
}
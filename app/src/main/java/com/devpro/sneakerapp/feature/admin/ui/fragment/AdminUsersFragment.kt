package com.devpro.sneakerapp.feature.admin.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.feature.profile.data.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import com.devpro.sneakerapp.core.utils.Constants

class AdminUsersFragment : Fragment() {
    private val firestore = FirebaseFirestore.getInstance()
    private lateinit var rvAdminUsers: RecyclerView
    private var allUsers: List<UserProfile> = emptyList()
    private lateinit var adapter: AdminUserAdapter
    private lateinit var tvSubtitle: TextView
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_admin_users, container, false)
        rvAdminUsers = view.findViewById(R.id.rvAdminUsers)
        rvAdminUsers.layoutManager = LinearLayoutManager(requireContext())
        tvSubtitle = view.findViewById(R.id.tvSubtitle)
        adapter = AdminUserAdapter(emptyList())
        rvAdminUsers.adapter = adapter
        
        val etSearchUsers = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etSearchUsers)
        etSearchUsers.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                applyFilters(s.toString())
            }
        })
        loadUsers()
        return view
    }
    
    private fun applyFilters(query: String) {
        val lowerQuery = query.lowercase()
        val filtered = allUsers.filter { user ->
            user.fullName.lowercase().contains(lowerQuery) || user.email.lowercase().contains(lowerQuery)
        }
        tvSubtitle.text = "${filtered.size} Customers"
        adapter.updateData(filtered)
    }
    
    private fun loadUsers() {
        firestore.collection(Constants.COLLECTION_USERS).get()
            .addOnSuccessListener { querySnapshot ->
                allUsers = querySnapshot.toObjects(UserProfile::class.java)
                tvSubtitle.text = "${allUsers.size} Customers"
                adapter.updateData(allUsers)
                applyFilters("")
            }
    }
    
    class AdminUserAdapter(private var users: List<UserProfile>) : RecyclerView.Adapter<AdminUserAdapter.UserViewHolder>() {
        
        fun updateData(newUsers: List<UserProfile>) {
            users = newUsers
            notifyDataSetChanged()
        }

        class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvUserName: TextView = view.findViewById(R.id.tvUserName)
            val tvUserContact: TextView = view.findViewById(R.id.tvUserContact)
            val tvUserStatus: TextView = view.findViewById(R.id.tvUserStatus)
            val ivAvatar: android.widget.ImageView = view.findViewById(R.id.ivAvatar)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_admin_user, parent, false)
            return UserViewHolder(view)
        }

        override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
            val user = users[position]
            holder.tvUserName.text = user.fullName.ifEmpty { "Khách hàng ${position + 1}" }
            
            val emailStr = user.email.ifEmpty { "No Email" }
            val phoneStr = user.phone.ifEmpty { "No Phone" }
            holder.tvUserContact.text = "$emailStr • $phoneStr"

            if (user.kPoints >= 1000) {
                holder.tvUserStatus.text = "VIP Member"
                holder.tvUserStatus.setBackgroundResource(R.drawable.bg_circle_solid)
                holder.tvUserStatus.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FF5E3A"))
                holder.tvUserStatus.setTextColor(android.graphics.Color.WHITE)
            } else if (user.kPoints > 0) {
                holder.tvUserStatus.text = "Active"
                holder.tvUserStatus.setBackgroundResource(R.drawable.bg_circle_solid)
                holder.tvUserStatus.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#4B4A4B"))
                holder.tvUserStatus.setTextColor(android.graphics.Color.WHITE)
            } else {
                holder.tvUserStatus.text = "New"
                holder.tvUserStatus.setBackgroundResource(R.drawable.bg_circle_outline)
                holder.tvUserStatus.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#2D2321"))
                holder.tvUserStatus.setTextColor(android.graphics.Color.parseColor("#A09695"))
            }

            if (user.avatarUrl.isNotEmpty()) {
                com.bumptech.glide.Glide.with(holder.itemView.context)
                    .load(user.avatarUrl)
                    .placeholder(android.R.drawable.ic_menu_myplaces)
                    .into(holder.ivAvatar)
            } else {
                holder.ivAvatar.setImageResource(android.R.drawable.ic_menu_myplaces)
            }
        }

        override fun getItemCount() = users.size
    }
}

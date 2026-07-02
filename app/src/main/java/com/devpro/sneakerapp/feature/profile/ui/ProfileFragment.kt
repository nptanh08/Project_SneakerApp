package com.devpro.sneakerapp.feature.profile.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.feature.auth.ui.LoginActivity
import com.devpro.sneakerapp.feature.history.ui.HistoryOrderActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth

class ProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnLogout = view.findViewById<MaterialButton>(R.id.btnLogout)
        val btnHistory = view.findViewById<View>(R.id.btnCartHistory)

        btnHistory.setOnClickListener {
            val intent = Intent(requireContext(), HistoryOrderActivity::class.java)
            startActivity(intent)
        }

        btnLogout.setOnClickListener {
            // Đăng xuất khỏi Firebase để xoá phiên đăng nhập hiện tại
            FirebaseAuth.getInstance().signOut()

            Toast.makeText(requireContext(), "Đăng xuất thành công!", Toast.LENGTH_SHORT).show()
            
            // Chuyển hướng về màn hình Đăng Nhập
            val intent = Intent(requireActivity(), LoginActivity::class.java)
            // Xóa sạch lịch sử các màn hình cũ
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

    }
}
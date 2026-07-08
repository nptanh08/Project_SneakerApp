package com.devpro.sneakerapp.feature.profile.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.core.network.NetworkResult
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.feature.auth.ui.LoginActivity
import com.devpro.sneakerapp.feature.history.ui.HistoryOrderActivity
import com.devpro.sneakerapp.feature.profile.viewmodel.ProfileViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import kotlinx.serialization.StringFormat
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale
import kotlin.getValue

class ProfileFragment : Fragment() {
    private lateinit var viewModel: ProfileViewModel
    private var currentName = ""
    private var currentPhone = ""
    private lateinit var btnEditProfile: MaterialCardView
    private lateinit var btnLogout: MaterialButton
    private lateinit var btnHistory: MaterialCardView
    private lateinit var btnAddress: View
    private lateinit var tvUserName: TextView
    private lateinit var tvJoinDate: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnLogout = view.findViewById(R.id.btnLogout)
        btnHistory = view.findViewById(R.id.btnCartHistory)
        btnEditProfile = view.findViewById(R.id.btnEditProfile)
        tvUserName = view.findViewById(R.id.tvUserName)
        tvJoinDate = view.findViewById(R.id.tvJoinDate)
        viewModel = ViewModelProvider(this)[ProfileViewModel::class.java]

        viewModel.userProfile.observe(viewLifecycleOwner) { result ->
            when (result) {
                is NetworkResult.Success -> {
                    result.data?.let { userProfile ->
                        tvUserName.text = userProfile.fullName
                        val getDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

                        tvJoinDate.text =
                            String.format("Thành viên từ ${getDate.format(Date(userProfile.createdAt))} ")
                        currentName = userProfile.fullName
                        currentPhone = userProfile.phone
                    }
                }

                is NetworkResult.Error -> {
                    Toast.makeText(
                        context,
                        "Lỗi tải thông tin: ${result.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                is NetworkResult.Loading -> {
                    tvUserName.text = "Đang tải..."

                }
            }
        }

        setListener()


    }

    private fun setListener() {
        btnHistory.setOnClickListener {
            val intent = Intent(requireContext(), HistoryOrderActivity::class.java)
            startActivity(intent)
        }

        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            Toast.makeText(requireContext(), "Đăng xuất thành công!", Toast.LENGTH_SHORT).show()
            val intent = Intent(requireActivity(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        btnEditProfile.setOnClickListener {
            val intent = Intent(requireContext(), EditProfileActivity::class.java)
            intent.putExtra(Constants.EXTRA_NAME, currentName)
            intent.putExtra(Constants.EXTRA_PHONE, currentPhone)
//            Toast.makeText(requireContext(), "$currentName $currentPhone", Toast.LENGTH_SHORT).show()
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.getUserProfile()
    }

}
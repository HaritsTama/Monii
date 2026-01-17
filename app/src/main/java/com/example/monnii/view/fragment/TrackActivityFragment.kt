package com.example.monnii.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.monnii.MainActivity
import com.example.monnii.databinding.FragmentTrackActivityBinding
import com.example.monnii.databinding.DialogCreateRoomBinding
import com.example.monnii.databinding.DialogJoinRoomBinding
import com.example.monnii.modeldata.Room
import com.example.monnii.view.adapter.RoomAdapter
import com.example.monnii.viewmodel.RoomViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class TrackActivityFragment : Fragment() {

    private var _binding: FragmentTrackActivityBinding? = null
    private val binding get() = _binding!!
    
    private val roomViewModel: RoomViewModel by activityViewModels()
    private lateinit var adapter: RoomAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTrackActivityBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupButtons()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = RoomAdapter { room ->
            roomViewModel.enterRoom(room)
            (activity as? MainActivity)?.navigateToRoomDetail()
        }
        binding.rvRooms.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@TrackActivityFragment.adapter
        }
    }

    private fun setupButtons() {
        binding.btnCreateRoom.setOnClickListener {
            showCreateRoomDialog()
        }
        
        binding.btnJoinRoom.setOnClickListener {
            showJoinRoomDialog()
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                roomViewModel.uiState.collect { state ->
                    binding.progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
                    
                    adapter.submitList(state.userRooms)
                    binding.tvEmpty.visibility = if (state.userRooms.isEmpty()) View.VISIBLE else View.GONE
                    binding.rvRooms.visibility = if (state.userRooms.isEmpty()) View.GONE else View.VISIBLE
                    
                    state.error?.let { error ->
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                        roomViewModel.clearError()
                    }
                    
                    state.successMessage?.let { message ->
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        roomViewModel.clearSuccessMessage()
                    }
                }
            }
        }
    }

    private fun showCreateRoomDialog() {
        val dialogBinding = DialogCreateRoomBinding.inflate(layoutInflater)
        
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogBinding.root)
            .create()
        
        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        
        dialogBinding.btnCreate.setOnClickListener {
            val name = dialogBinding.etRoomName.text.toString().trim()
            
            if (name.isEmpty()) {
                Toast.makeText(context, "Harap isi nama ruangan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            roomViewModel.createRoom(name)
            dialog.dismiss()
        }
        
        dialog.show()
    }

    private fun showJoinRoomDialog() {
        val dialogBinding = DialogJoinRoomBinding.inflate(layoutInflater)
        
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogBinding.root)
            .create()
        
        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        
        dialogBinding.btnJoin.setOnClickListener {
            val code = dialogBinding.etRoomCode.text.toString().trim()
            
            if (code.length != 6) {
                Toast.makeText(context, "Kode harus 6 digit", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            roomViewModel.joinRoom(code)
            dialog.dismiss()
        }
        
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

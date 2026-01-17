package com.example.monnii.view.fragment

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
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
import com.example.monnii.databinding.FragmentRoomDetailBinding
import com.example.monnii.databinding.DialogAddRoomExpenseBinding
import com.example.monnii.modeldata.RoomMember
import com.example.monnii.view.adapter.RoomExpenseAdapter
import com.example.monnii.view.adapter.RoomMemberAdapter
import com.example.monnii.view.util.CurrencyUtils
import com.example.monnii.viewmodel.RoomViewModel
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class RoomDetailFragment : Fragment() {

    private var _binding: FragmentRoomDetailBinding? = null
    private val binding get() = _binding!!
    
    private val roomViewModel: RoomViewModel by activityViewModels()
    private lateinit var memberAdapter: RoomMemberAdapter
    private lateinit var expenseAdapter: RoomExpenseAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRoomDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupPieChart()
        setupRecyclerViews()
        setupButtons()
        observeData()
    }

    private fun setupPieChart() {
        binding.pieChart.apply {
            setUsePercentValues(true)
            description.isEnabled = false
            isDrawHoleEnabled = true
            setHoleColor(Color.TRANSPARENT)
            holeRadius = 50f
            transparentCircleRadius = 55f
            setDrawEntryLabels(false)
            legend.isEnabled = true
            legend.textSize = 11f
        }
    }

    private fun setupRecyclerViews() {
        memberAdapter = RoomMemberAdapter()
        binding.rvMembers.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = memberAdapter
        }
        
        expenseAdapter = RoomExpenseAdapter(
            getMemberColor = { userId ->
                roomViewModel.uiState.value.members.find { it.userId == userId }?.color ?: Color.GRAY
            },
            getMemberName = { userId ->
                roomViewModel.uiState.value.members.find { it.userId == userId }?.userName ?: "Unknown"
            }
        )
        binding.rvExpenses.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = expenseAdapter
        }
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener {
            roomViewModel.exitRoom()
            (activity as? MainActivity)?.onBackPressed()
        }
        
        binding.btnCopyCode.setOnClickListener {
            val code = roomViewModel.getRoomCode()
            if (code != null) {
                val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Room Code", code)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(context, "Kode $code disalin!", Toast.LENGTH_SHORT).show()
            }
        }
        
        binding.btnLeaveRoom.setOnClickListener {
            showLeaveConfirmation()
        }
        
        binding.fabAddExpense.setOnClickListener {
            showAddExpenseDialog()
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                roomViewModel.uiState.collect { state ->
                    // Room info
                    state.currentRoom?.let { room ->
                        binding.tvRoomName.text = room.name
                        binding.tvRoomCode.text = "Kode: ${room.code}"
                    }
                    
                    // Members with their expense totals
                    val membersWithTotals = state.members.map { member ->
                        val total = state.memberExpenseTotals[member.userId] ?: 0L
                        member to total
                    }
                    memberAdapter.submitList(membersWithTotals)
                    
                    // Expenses
                    expenseAdapter.submitList(state.expenses)
                    binding.tvEmptyExpenses.visibility = if (state.expenses.isEmpty()) View.VISIBLE else View.GONE
                    binding.rvExpenses.visibility = if (state.expenses.isEmpty()) View.GONE else View.VISIBLE
                    
                    // Total
                    binding.tvTotalExpense.text = "Total: ${CurrencyUtils.formatRupiahSimple(state.totalExpenses)}"
                    
                    // Update pie chart and legend
                    updatePieChart(state.members.map { it.userId to it.userName to it.color }, state.memberExpenseTotals, state.totalExpenses)
                    updateLegend(state.members, state.memberExpenseTotals)
                    
                    // Messages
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

    private fun updatePieChart(
        members: List<Triple<String, String, Int>>,
        totals: Map<String, Long>,
        totalExpenses: Long
    ) {
        if (totalExpenses <= 0) {
            binding.pieChart.visibility = View.GONE
            binding.tvNoExpenses.visibility = View.VISIBLE
            return
        }
        
        binding.pieChart.visibility = View.VISIBLE
        binding.tvNoExpenses.visibility = View.GONE
        
        val entries = mutableListOf<PieEntry>()
        val colors = mutableListOf<Int>()
        
        members.forEach { (userId, userName, color) ->
            val userTotal = totals[userId] ?: 0L
            if (userTotal > 0) {
                val percentage = (userTotal.toFloat() / totalExpenses.toFloat()) * 100f
                entries.add(PieEntry(percentage, userName))
                colors.add(color)
            }
        }
        
        if (entries.isEmpty()) {
            binding.pieChart.visibility = View.GONE
            binding.tvNoExpenses.visibility = View.VISIBLE
            return
        }
        
        val dataSet = PieDataSet(entries, "").apply {
            this.colors = colors
            valueTextSize = 12f
            valueTextColor = Color.WHITE
            valueFormatter = PercentFormatter(binding.pieChart)
            sliceSpace = 2f
        }
        
        binding.pieChart.data = PieData(dataSet)
        binding.pieChart.invalidate()
    }
    
    private fun updateLegend(members: List<RoomMember>, totals: Map<String, Long>) {
        binding.llLegend.removeAllViews()
        
        members.forEach { member ->
            val total = totals[member.userId] ?: 0L
            if (total > 0) {
                val legendItem = layoutInflater.inflate(
                    com.example.monnii.R.layout.item_chart_legend, 
                    binding.llLegend, 
                    false
                )
                
                val colorView = legendItem.findViewById<View>(com.example.monnii.R.id.viewLegendColor)
                val nameText = legendItem.findViewById<android.widget.TextView>(com.example.monnii.R.id.tvLegendName)
                val amountText = legendItem.findViewById<android.widget.TextView>(com.example.monnii.R.id.tvLegendAmount)
                
                val drawable = android.graphics.drawable.GradientDrawable().apply {
                    shape = android.graphics.drawable.GradientDrawable.OVAL
                    setColor(member.color)
                }
                colorView.background = drawable
                nameText.text = member.userName
                amountText.text = CurrencyUtils.formatRupiahSimple(total)
                
                binding.llLegend.addView(legendItem)
            }
        }
        
        // Show or hide legend based on data
        binding.llLegend.visibility = if (binding.llLegend.childCount > 0) View.VISIBLE else View.GONE
    }

    private fun showAddExpenseDialog() {
        val dialogBinding = DialogAddRoomExpenseBinding.inflate(layoutInflater)
        
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogBinding.root)
            .create()
        
        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        
        dialogBinding.btnSave.setOnClickListener {
            val name = dialogBinding.etExpenseName.text.toString().trim()
            val amountStr = dialogBinding.etExpenseAmount.text.toString().trim()
            
            if (name.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(context, "Harap isi semua field", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val amount = amountStr.toLongOrNull() ?: 0L
            if (amount <= 0) {
                Toast.makeText(context, "Jumlah harus lebih dari 0", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            roomViewModel.addExpense(name, amount)
            dialog.dismiss()
        }
        
        dialog.show()
    }

    private fun showLeaveConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Keluar Ruangan")
            .setMessage("Apakah Anda yakin ingin keluar dari ruangan ini?")
            .setPositiveButton("Keluar") { _, _ ->
                roomViewModel.leaveRoom()
                (activity as? MainActivity)?.onBackPressed()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

private infix fun <A, B, C> Pair<A, B>.to(third: C): Triple<A, B, C> = Triple(first, second, third)

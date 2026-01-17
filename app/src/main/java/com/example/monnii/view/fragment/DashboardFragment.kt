package com.example.monnii.view.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.monnii.databinding.FragmentDashboardBinding
import com.example.monnii.modeldata.CategoryBudget
import com.example.monnii.view.util.CurrencyUtils
import com.example.monnii.viewmodel.BudgetUiState
import com.example.monnii.viewmodel.BudgetViewModel
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    
    private val budgetViewModel: BudgetViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupPieChart()
        observeData()
    }

    private fun setupPieChart() {
        binding.pieChart.apply {
            setUsePercentValues(true)
            description.isEnabled = false
            isDrawHoleEnabled = true
            setHoleColor(Color.TRANSPARENT)
            holeRadius = 58f
            transparentCircleRadius = 61f
            setDrawEntryLabels(false)
            legend.isEnabled = true
            legend.textSize = 12f
            centerText = "Ringkasan Anggaran"
            setCenterTextSize(16f)
            setCenterTextColor(Color.DKGRAY)
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                budgetViewModel.uiState.collect { state ->
                    binding.tvTotalIncome.text = CurrencyUtils.formatRupiahSimple(state.totalMonthlyIncome)
                    binding.tvTotalExpense.text = CurrencyUtils.formatRupiahSimple(state.totalExpenses)
                    binding.tvRemainingBudget.text = CurrencyUtils.formatRupiahSimple(state.remainingBudget)
                    
                    binding.tvRemainingBudget.setTextColor(
                        if (state.remainingBudget >= 0) Color.parseColor("#4CAF50")
                        else Color.parseColor("#F44336")
                    )
                    
                    if (state.totalMonthlyIncome <= 0) {
                        binding.pieChart.visibility = View.GONE
                        binding.tvNoData.visibility = View.VISIBLE
                        binding.tvNoData.text = "Belum ada pemasukan"
                    } else {
                        binding.pieChart.visibility = View.VISIBLE
                        binding.tvNoData.visibility = View.GONE
                        updatePieChart(state)
                    }
                    
                    // Update budget exceeded display
                    updateBudgetExceeded(state)
                }
            }
        }
    }
    
    private fun updateBudgetExceeded(state: BudgetUiState) {
        val exceededBudgets = state.categoryBudgets.filter { it.exceededAmount > 0 }
        
        if (exceededBudgets.isEmpty()) {
            binding.cardBudgetExceeded.visibility = View.GONE
        } else {
            binding.cardBudgetExceeded.visibility = View.VISIBLE
            
            val exceededText = StringBuilder()
            exceededBudgets.forEachIndexed { index, budget ->
                if (index > 0) exceededText.append("\n")
                exceededText.append("• ${budget.category}: Melebihi ${CurrencyUtils.formatRupiahSimple(budget.exceededAmount)}")
                exceededText.append("\n  (Budget: ${CurrencyUtils.formatRupiahSimple(budget.budgetLimit)}, Pengeluaran: ${CurrencyUtils.formatRupiahSimple(budget.totalExpense)})")
            }
            binding.tvBudgetExceededContent.text = exceededText.toString()
        }
    }

    private fun updatePieChart(state: BudgetUiState) {
        val entries = mutableListOf<PieEntry>()
        val sliceColors = mutableListOf<Int>()

        state.categoryBudgets.forEach { budget ->
            if (budget.totalExpense > 0) {
                entries.add(PieEntry(budget.percentage, budget.category))
                // Gunakan warna dari kategori yang sudah di-set
                sliceColors.add(budget.categoryColor)
            } else if (budget.remaining > 0) {
                entries.add(PieEntry(budget.percentage, budget.category))
                // Warna hijau untuk sisa budget
                sliceColors.add(budget.categoryColor)
            }
        }

        if (entries.isEmpty()) {
             binding.pieChart.visibility = View.GONE
            binding.tvNoData.visibility = View.VISIBLE
            binding.tvNoData.text = "Pemasukan sesuai dengan pengeluaran"
            return
        }

        val dataSet = PieDataSet(entries, "").apply {
            colors = sliceColors
            sliceSpace = 3f
            selectionShift = 5f
            valueTextSize = 12f
            valueTextColor = Color.WHITE
            valueFormatter = PercentFormatter(binding.pieChart)
        }

        binding.pieChart.data = PieData(dataSet)
        binding.pieChart.invalidate() 
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

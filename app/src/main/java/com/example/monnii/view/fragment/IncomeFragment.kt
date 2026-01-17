package com.example.monnii.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.monnii.databinding.FragmentIncomeBinding
import com.example.monnii.databinding.DialogAddIncomeBinding
import com.example.monnii.modeldata.Frequency
import com.example.monnii.modeldata.Income
import com.example.monnii.view.adapter.IncomeAdapter
import com.example.monnii.viewmodel.BudgetViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class IncomeFragment : Fragment() {

    private var _binding: FragmentIncomeBinding? = null
    private val binding get() = _binding!!
    
    private val budgetViewModel: BudgetViewModel by activityViewModels()
    private lateinit var adapter: IncomeAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIncomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupFab()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = IncomeAdapter { income ->
            showDeleteConfirmation(income)
        }
        binding.rvIncomes.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@IncomeFragment.adapter
        }
    }

    private fun setupFab() {
        binding.fabAddIncome.setOnClickListener {
            showAddIncomeDialog()
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                budgetViewModel.uiState.collect { state ->
                    adapter.submitList(state.incomes)
                    binding.tvEmpty.visibility = if (state.incomes.isEmpty()) View.VISIBLE else View.GONE
                    binding.rvIncomes.visibility = if (state.incomes.isEmpty()) View.GONE else View.VISIBLE
                    
                    state.error?.let { error ->
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                        budgetViewModel.clearError()
                    }
                }
            }
        }
    }

    private fun showAddIncomeDialog() {
        val dialogBinding = DialogAddIncomeBinding.inflate(layoutInflater)
        
        // Setup frequency dropdown
        val frequencyAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            Frequency.getDisplayList()
        )
        dialogBinding.actvFrequency.setAdapter(frequencyAdapter)
        dialogBinding.actvFrequency.setText(Frequency.MONTHLY.displayName, false)
        
        dialogBinding.actvFrequency.setOnItemClickListener { _, _, position, _ ->
            val selectedFrequency = Frequency.values()[position]
            if (selectedFrequency == Frequency.CUSTOM) {
                dialogBinding.tilCustomDays.visibility = View.VISIBLE
            } else {
                dialogBinding.tilCustomDays.visibility = View.GONE
                dialogBinding.etCustomDays.text?.clear()
            }
        }
        
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogBinding.root)
            .create()
        
        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        
        dialogBinding.btnSave.setOnClickListener {
            val name = dialogBinding.etIncomeName.text.toString().trim()
            val amountStr = dialogBinding.etIncomeAmount.text.toString().trim()
            val frequencyStr = dialogBinding.actvFrequency.text.toString()
            val customDaysStr = dialogBinding.etCustomDays.text.toString().trim()
            
            if (name.isEmpty()) {
                Toast.makeText(context, "Harap isi nama pemasukan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (amountStr.isEmpty()) {
                Toast.makeText(context, "Harap isi jumlah pemasukan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (frequencyStr.isEmpty()) {
                Toast.makeText(context, "Harap pilih frekuensi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val frequency = Frequency.values().find { it.displayName == frequencyStr } ?: Frequency.MONTHLY
            
            if (frequency == Frequency.CUSTOM && customDaysStr.isEmpty()) {
                Toast.makeText(context, "Harap isi jumlah hari untuk frekuensi custom", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val amount = amountStr.toLongOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(context, "Jumlah harus berupa angka yang valid dan lebih dari 0", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val customDays = customDaysStr.toIntOrNull() ?: 0
            
            budgetViewModel.addIncome(name, amount, frequency, customDays)
            dialog.dismiss()
        }
        
        dialog.show()
    }

    private fun showDeleteConfirmation(income: Income) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Pemasukan")
            .setMessage("Apakah Anda yakin ingin menghapus ${income.name}?")
            .setPositiveButton("Hapus") { _, _ ->
                budgetViewModel.deleteIncome(income)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

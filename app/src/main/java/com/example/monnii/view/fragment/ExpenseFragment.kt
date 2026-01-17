package com.example.monnii.view.fragment

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.GridLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.monnii.databinding.FragmentExpenseBinding
import com.example.monnii.databinding.DialogSetCategoryBinding
import com.example.monnii.databinding.DialogAddLabelBinding
import com.example.monnii.databinding.DialogQuickExpenseBinding
import com.example.monnii.databinding.DialogColorPickerBinding
import com.example.monnii.modeldata.Expense
import com.example.monnii.modeldata.ExpenseCategory
import com.example.monnii.modeldata.ExpenseLabel
import com.example.monnii.view.adapter.ExpenseAdapter
import com.example.monnii.viewmodel.BudgetViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class ExpenseFragment : Fragment() {

    private var _binding: FragmentExpenseBinding? = null
    private val binding get() = _binding!!
    
    private val budgetViewModel: BudgetViewModel by activityViewModels()
    private lateinit var adapter: ExpenseAdapter
    
    private var selectedColor: Int = Color.parseColor("#F44336")
    private var currentCategoryForLabel: ExpenseCategory? = null

    private val colorOptions = listOf(
        Color.parseColor("#F44336"), Color.parseColor("#E91E63"), Color.parseColor("#9C27B0"),
        Color.parseColor("#673AB7"), Color.parseColor("#3F51B5"), Color.parseColor("#2196F3"),
        Color.parseColor("#03A9F4"), Color.parseColor("#00BCD4"), Color.parseColor("#009688"),
        Color.parseColor("#4CAF50"), Color.parseColor("#8BC34A"), Color.parseColor("#CDDC39"),
        Color.parseColor("#FFEB3B"), Color.parseColor("#FFC107"), Color.parseColor("#FF9800"),
        Color.parseColor("#FF5722"), Color.parseColor("#795548"), Color.parseColor("#9E9E9E"),
        Color.parseColor("#607D8B"), Color.parseColor("#000000")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExpenseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupButtons()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = ExpenseAdapter { expense -> showDeleteConfirmation(expense) }
        binding.rvExpenses.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ExpenseFragment.adapter
        }
    }

    private fun setupButtons() {
        binding.btnSetCategory.setOnClickListener { showSetCategoryDialog() }
        binding.fabAddExpense.setOnClickListener { showQuickExpenseDialog() }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                budgetViewModel.uiState.collect { state ->
                    adapter.submitList(state.expenses)
                    binding.tvEmpty.visibility = if (state.expenses.isEmpty()) View.VISIBLE else View.GONE
                    binding.rvExpenses.visibility = if (state.expenses.isEmpty()) View.GONE else View.VISIBLE
                    
                    state.error?.let {
                        Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                        budgetViewModel.clearError()
                    }
                }
            }
        }
    }

    // ========== DIALOG FLOWS ========== 
    private fun showSetCategoryDialog() {
        val dialogBinding = DialogSetCategoryBinding.inflate(layoutInflater)
        selectedColor = Color.parseColor("#F44336")
        
        val categories = budgetViewModel.uiState.value.expenseCategories
        val categoryNames = mutableListOf("+ Tambah Baru")
        categoryNames.addAll(categories.map { it.name })
        
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categoryNames)
        dialogBinding.actvCategorySelect.setAdapter(categoryAdapter)
        
        updateColorPreview(dialogBinding.viewColorPreview, selectedColor)
        
        dialogBinding.actvCategorySelect.setOnItemClickListener { _, _, position, _ ->
            if (position == 0) {
                dialogBinding.layoutNewCategory.visibility = View.VISIBLE
                dialogBinding.tilBudgetLimit.visibility = View.VISIBLE
                dialogBinding.tilBudgetLimit.hint = "Batas Anggaran Kategori Baru"
                dialogBinding.etBudgetLimit.text?.clear()
                dialogBinding.etBudgetLimit.isEnabled = true
            } else {
                dialogBinding.layoutNewCategory.visibility = View.GONE
                dialogBinding.tilBudgetLimit.visibility = View.GONE
                val selectedCategory = categories[position - 1]
                dialogBinding.etBudgetLimit.setText(selectedCategory.budgetLimit.toString())
                dialogBinding.etBudgetLimit.isEnabled = false
            }
        }
        
        dialogBinding.btnPickColor.setOnClickListener {
            showColorPickerDialog { color ->
                selectedColor = color
                updateColorPreview(dialogBinding.viewColorPreview, color)
            }
        }
        
        val dialog = MaterialAlertDialogBuilder(requireContext()).setView(dialogBinding.root).create()
        
        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        
        dialogBinding.btnNext.setOnClickListener {
            val selectedText = dialogBinding.actvCategorySelect.text.toString()
            val budgetLimitStr = dialogBinding.etBudgetLimit.text.toString().trim()
            val budgetLimit = budgetLimitStr.toLongOrNull() ?: 0L
            
            if (selectedText == "+ Tambah Baru") {
                val newCategoryName = dialogBinding.etNewCategoryName.text.toString().trim()
                if (newCategoryName.isEmpty()) {
                    Toast.makeText(context, "Harap isi nama kategori", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                budgetViewModel.addExpenseCategory(newCategoryName, selectedColor, budgetLimit)
                dialog.dismiss()
                
                viewLifecycleOwner.lifecycleScope.launch {
                    kotlinx.coroutines.delay(300)
                    val newCategory = budgetViewModel.uiState.value.expenseCategories.find { it.name == newCategoryName }
                    newCategory?.let { showAddLabelDialog(it) }
                }
            } else {
                val selectedCategory = categories.find { it.name == selectedText }
                if (selectedCategory != null) {
                    dialog.dismiss()
                    showAddLabelDialog(selectedCategory)
                } else {
                    Toast.makeText(context, "Pilih kategori terlebih dahulu", Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show()
    }
    
    private fun showAddLabelDialog(category: ExpenseCategory) {
        val dialogBinding = DialogAddLabelBinding.inflate(layoutInflater)
        currentCategoryForLabel = category
        
        dialogBinding.tvCategoryInfo.text = "Kategori: ${category.name}"
        
        val dialog = MaterialAlertDialogBuilder(requireContext()).setView(dialogBinding.root).create()
        
        dialogBinding.btnBack.setOnClickListener {
            dialog.dismiss()
            showSetCategoryDialog()
        }
        
        dialogBinding.btnAddMore.setOnClickListener {
            val labelName = dialogBinding.etLabelName.text.toString().trim()
            val amountStr = dialogBinding.etLabelAmount.text.toString().trim()
            
            if (labelName.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(context, "Harap isi nama label dan jumlah", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val amount = amountStr.toLongOrNull() ?: 0L
            budgetViewModel.addExpenseLabel(category.id, labelName, amount)
            
            dialogBinding.etLabelName.text?.clear()
            dialogBinding.etLabelAmount.text?.clear()
            Toast.makeText(context, "Label '$labelName' ditambahkan", Toast.LENGTH_SHORT).show()
        }
        
        dialogBinding.btnFinish.setOnClickListener {
            val labelName = dialogBinding.etLabelName.text.toString().trim()
            val amountStr = dialogBinding.etLabelAmount.text.toString().trim()
            
            if (labelName.isNotEmpty() && amountStr.isNotEmpty()) {
                val amount = amountStr.toLongOrNull() ?: 0L
                budgetViewModel.addExpenseLabel(category.id, labelName, amount)
            }
            
            dialog.dismiss()
            Toast.makeText(context, "Kategori berhasil diatur", Toast.LENGTH_SHORT).show()
        }
        dialog.show()
    }
    
    private fun showColorPickerDialog(onColorSelected: (Int) -> Unit) {
        val dialogBinding = DialogColorPickerBinding.inflate(layoutInflater)
        var tempSelectedColor = selectedColor
        
        dialogBinding.gridColors.removeAllViews()
        colorOptions.forEach { color ->
            val colorView = View(requireContext()).apply {
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 60.dpToPx()
                    height = 60.dpToPx()
                    setMargins(8, 8, 8, 8)
                }
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(color)
                    if (color == tempSelectedColor) setStroke(4, Color.BLACK)
                }
                setOnClickListener {
                    tempSelectedColor = color
                    for (i in 0 until dialogBinding.gridColors.childCount) {
                        val child = dialogBinding.gridColors.getChildAt(i)
                        (child.background as? GradientDrawable)?.setStroke(if (colorOptions[i] == tempSelectedColor) 4 else 0, Color.BLACK)
                    }
                }
            }
            dialogBinding.gridColors.addView(colorView)
        }
        
        val dialog = MaterialAlertDialogBuilder(requireContext()).setView(dialogBinding.root).create()
        
        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        dialogBinding.btnSelect.setOnClickListener {
            onColorSelected(tempSelectedColor)
            dialog.dismiss()
        }
        dialog.show()
    }
    
    private fun showQuickExpenseDialog() {
        val dialogBinding = DialogQuickExpenseBinding.inflate(layoutInflater)
        val categories = budgetViewModel.uiState.value.expenseCategories
        
        if (categories.isEmpty()) {
            Toast.makeText(context, "Belum ada kategori. Silakan buat kategori terlebih dahulu.", Toast.LENGTH_LONG).show()
            showSetCategoryDialog()
            return
        }
        
        val categoryNames = categories.map { it.name }
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categoryNames)
        dialogBinding.actvCategory.setAdapter(categoryAdapter)
        
        var selectedCategory: ExpenseCategory? = null
        var selectedLabel: ExpenseLabel? = null
        
        dialogBinding.actvCategory.setOnItemClickListener { _, _, position, _ ->
            selectedCategory = categories[position]
            selectedLabel = null
            dialogBinding.actvLabel.text?.clear()
            dialogBinding.etAmount.text?.clear()
            dialogBinding.etAmount.isEnabled = true
            
            val labels = budgetViewModel.getLabelsForCategory(categories[position].id)
            val labelNames = mutableListOf("Tidak ada (input manual)")
            labelNames.addAll(labels.map { "${it.name} (Rp ${formatAmount(it.presetAmount)})" })
            
            val labelAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, labelNames)
            dialogBinding.actvLabel.setAdapter(labelAdapter)
        }
        
        dialogBinding.actvLabel.setOnItemClickListener { _, _, position, _ ->
            if (position == 0) {
                selectedLabel = null
                dialogBinding.etAmount.text?.clear()
                dialogBinding.etAmount.isEnabled = true
            } else {
                selectedCategory?.let { cat ->
                    val labels = budgetViewModel.getLabelsForCategory(cat.id)
                    selectedLabel = labels.getOrNull(position - 1)
                    selectedLabel?.let { label ->
                        dialogBinding.etAmount.setText(label.presetAmount.toString())
                        dialogBinding.etAmount.isEnabled = false
                    }
                }
            }
        }
        
        val dialog = MaterialAlertDialogBuilder(requireContext()).setView(dialogBinding.root).create()
        
        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        
        dialogBinding.btnSave.setOnClickListener {
            val category = selectedCategory
            val amountStr = dialogBinding.etAmount.text.toString().trim()
            val labelText = dialogBinding.actvLabel.text.toString().trim()
            
            if (category == null) {
                Toast.makeText(context, "Pilih kategori terlebih dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (labelText.isEmpty()) {
                Toast.makeText(context, "Pilih label terlebih dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (amountStr.isEmpty()) {
                Toast.makeText(context, "Harap isi jumlah pengeluaran", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val amount = amountStr.toLongOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(context, "Jumlah harus berupa angka yang valid dan lebih dari 0", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val expenseName = selectedLabel?.name ?: "Pengeluaran"
            
            budgetViewModel.addExpenseWithCategory(expenseName, amount, category.id, category.name, selectedLabel?.id)
            
            dialog.dismiss()
            Toast.makeText(context, "Pengeluaran berhasil ditambahkan", Toast.LENGTH_SHORT).show()
        }
        dialog.show()
    }

    private fun showDeleteConfirmation(expense: Expense) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Pengeluaran")
            .setMessage("Apakah Anda yakin ingin menghapus ${expense.name}?")
            .setPositiveButton("Hapus") { _, _ -> budgetViewModel.deleteExpense(expense) }
            .setNegativeButton("Batal", null)
            .show()
    }
    
    private fun updateColorPreview(view: View, color: Int) {
        (view.background as? GradientDrawable)?.setColor(color) ?: run {
            view.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(color)
            }
        }
    }
    
    private fun formatAmount(amount: Long): String {
        return when {
            amount >= 1_000_000 -> "${amount / 1_000_000}jt"
            amount >= 1_000 -> "${amount / 1_000}k"
            else -> amount.toString()
        }
    }
    
    private fun Int.dpToPx(): Int = (this * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

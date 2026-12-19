package br.edu.utfpr.bill_splitter_mvp.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.edu.utfpr.bill_splitter_mvp.R
import br.edu.utfpr.bill_splitter_mvp.data.DatabaseHandler
import br.edu.utfpr.bill_splitter_mvp.databinding.ActivityAddExpenseBinding
import br.edu.utfpr.bill_splitter_mvp.model.Expense
import br.edu.utfpr.bill_splitter_mvp.model.Money

/** Add expenses (Q3): shared (split among everyone) or paid by one person. */
class AddExpenseActivity : AppCompatActivity() {

    private lateinit var binding : ActivityAddExpenseBinding
    private lateinit var database : DatabaseHandler
    private lateinit var adapter : ExpenseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddExpenseBinding.inflate( layoutInflater )
        setContentView( binding.root )

        // keeps the content out of the status and navigation bars and above the keyboard
        ViewCompat.setOnApplyWindowInsetsListener( binding.main ) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, maxOf(systemBars.bottom, keyboard.bottom))
            insets
        }

        database = DatabaseHandler.getInstance( this )
        adapter = ExpenseAdapter( this, mutableListOf() )
        binding.lvExpenses.adapter = adapter

        setButtonListener()
        updatePayerState()
    }

    override fun onStart() {
        super.onStart()
        loadPayers()
        loadExpenses()
    }

    private fun setButtonListener() {

        binding.btBack.setOnClickListener {
            finish()
        }

        binding.cbShared.setOnCheckedChangeListener { _, _ ->
            updatePayerState()
        }

        binding.btAddExpense.setOnClickListener {
            btAddExpenseOnClick()
        }

    }

    // a shared expense has no payer: the Spinner is disabled while the box is checked
    private fun updatePayerState() {
        val shared = binding.cbShared.isChecked
        binding.spPayer.isEnabled = !shared
        binding.spPayer.alpha = if ( shared ) 0.5f else 1f
    }

    private fun btAddExpenseOnClick() {
        val amount = Money.parse( binding.etAmount.text.toString() )

        if ( amount == null || amount <= 0.0 ) {
            Toast.makeText( this, R.string.amount_invalid, Toast.LENGTH_SHORT ).show()
            return
        }

        // without people there is nobody to split with or to pay
        if ( binding.spPayer.adapter == null || binding.spPayer.adapter.isEmpty ) {
            Toast.makeText( this, R.string.register_people_first, Toast.LENGTH_SHORT ).show()
            return
        }

        val shared = binding.cbShared.isChecked
        val payer = if ( shared ) null else binding.spPayer.selectedItem as String

        // the description is optional: blank becomes null in the database
        val description = binding.etDescription.text.toString().trim().ifEmpty { null }

        database.insertExpense( Expense( amount = amount, shared = shared, payer = payer, description = description ) )

        Toast.makeText( this, R.string.expense_added, Toast.LENGTH_SHORT ).show()
        binding.etAmount.text.clear()
        binding.etDescription.text.clear()
        loadExpenses()
    }

    // the Spinner lists the people of the split
    private fun loadPayers() {
        val names = database.getSplitParticipants().map { it.name }
        binding.spPayer.adapter = ArrayAdapter( this, android.R.layout.simple_spinner_dropdown_item, names )
    }

    // reloads the list and the counter from the database
    private fun loadExpenses() {
        val expenses = database.getExpenses()

        adapter.clear()
        adapter.addAll( expenses )

        val count = expenses.size
        binding.tvExpensesCount.text =
            if ( count == 0 ) getString( R.string.expenses_count_zero )
            else resources.getQuantityString( R.plurals.expenses_count, count, count )
    }
}

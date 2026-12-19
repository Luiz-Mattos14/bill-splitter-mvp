package br.edu.utfpr.bill_splitter_mvp.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import br.edu.utfpr.bill_splitter_mvp.R
import br.edu.utfpr.bill_splitter_mvp.data.DatabaseHandler
import br.edu.utfpr.bill_splitter_mvp.databinding.ActivityAddExpenseBinding
import br.edu.utfpr.bill_splitter_mvp.ui.adapter.ExpenseAdapter
import br.edu.utfpr.bill_splitter_mvp.model.Expense
import br.edu.utfpr.bill_splitter_mvp.model.Money

/** Add expenses (Q3): shared (split among everyone) or paid by one person. */
class AddExpenseActivity : AppCompatActivity() {

    private lateinit var binding : ActivityAddExpenseBinding
    private lateinit var database : DatabaseHandler
    private lateinit var adapter : ExpenseAdapter

    /**
     * Inflates the screen, applies the window insets, gets the database and creates the list adapter.
     *
     * @param savedInstanceState state saved by the system, not used here
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddExpenseBinding.inflate( layoutInflater )
        setContentView( binding.root )

        // keeps the content out of the system bars and above the keyboard
        binding.main.applySystemBarsPadding( includeKeyboard = true )

        database = DatabaseHandler.getInstance( this )
        adapter = ExpenseAdapter( this, mutableListOf() )
        binding.lvExpenses.adapter = adapter

        setButtonListener()
        updatePayerState()
    }

    /**
     * Reloads the payers and the launched expenses every time the screen comes back.
     */
    override fun onStart() {
        super.onStart()
        loadPayers()
        loadExpenses()
    }

    /**
     * Wires the back arrow, the Shared Expense box and the Add Expense button.
     */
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

    /**
     * A shared expense has no payer: the Spinner is disabled while the box is checked.
     */
    private fun updatePayerState() {
        val shared = binding.cbShared.isChecked
        binding.spPayer.isEnabled = !shared
        binding.spPayer.alpha = if ( shared ) 0.5f else 1f
    }

    /**
     * Validates the amount and saves the expense. Without a valid amount or without people it only shows a message.
     */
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

    /**
     * Fills the Spinner with the people of the split.
     */
    private fun loadPayers() {
        val names = database.getSplitParticipants().map { it.name }
        binding.spPayer.adapter = ArrayAdapter( this, android.R.layout.simple_spinner_dropdown_item, names )
    }

    /**
     * Reloads the expenses list and the counter from the database.
     */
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

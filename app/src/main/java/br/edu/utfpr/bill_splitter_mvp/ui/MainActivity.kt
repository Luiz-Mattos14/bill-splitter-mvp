package br.edu.utfpr.bill_splitter_mvp.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import br.edu.utfpr.bill_splitter_mvp.databinding.ActivityMainBinding

/** Main menu (Q1): entry point to the three screens. */
class MainActivity : AppCompatActivity() {

    private lateinit var binding : ActivityMainBinding

    /**
     * Inflates the menu, applies the window insets and wires the three cards.
     *
     * @param savedInstanceState state saved by the system, not used here
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate( layoutInflater )
        setContentView( binding.root )

        // keeps the content out of the system bars
        binding.main.applySystemBarsPadding()

        setButtonListener()
    }

    /**
     * Wires the clicks of the three menu cards.
     */
    private fun setButtonListener() {

        binding.cvRegisterPerson.setOnClickListener {
            cvRegisterPersonOnClick()
        }

        binding.cvAddExpense.setOnClickListener {
            cvAddExpenseOnClick()
        }

        binding.cvSplitBill.setOnClickListener {
            cvSplitBillOnClick()
        }

    }

    /**
     * Opens the register person screen.
     */
    private fun cvRegisterPersonOnClick() {
        val intent = Intent( this, RegisterPersonActivity::class.java )
        startActivity( intent )
    }

    /**
     * Opens the add expense screen.
     */
    private fun cvAddExpenseOnClick() {
        val intent = Intent( this, AddExpenseActivity::class.java )
        startActivity( intent )
    }

    /**
     * Opens the split the bill screen.
     */
    private fun cvSplitBillOnClick() {
        val intent = Intent( this, SplitBillActivity::class.java )
        startActivity( intent )
    }
}

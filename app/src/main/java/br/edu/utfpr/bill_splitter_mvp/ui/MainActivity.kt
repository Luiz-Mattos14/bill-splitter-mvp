package br.edu.utfpr.bill_splitter_mvp.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.edu.utfpr.bill_splitter_mvp.databinding.ActivityMainBinding

/** Main menu (Q1): entry point to the three screens. */
class MainActivity : AppCompatActivity() {

    private lateinit var binding : ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate( layoutInflater )
        setContentView( binding.root )

        // keeps the content out of the status and navigation bars
        ViewCompat.setOnApplyWindowInsetsListener( binding.main ) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setButtonListener()
    }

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

    private fun cvRegisterPersonOnClick() {
        val intent = Intent( this, RegisterPersonActivity::class.java )
        startActivity( intent )
    }

    private fun cvAddExpenseOnClick() {
        val intent = Intent( this, AddExpenseActivity::class.java )
        startActivity( intent )
    }

    private fun cvSplitBillOnClick() {
        val intent = Intent( this, SplitBillActivity::class.java )
        startActivity( intent )
    }
}

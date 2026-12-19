package br.edu.utfpr.bill_splitter_mvp.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.edu.utfpr.bill_splitter_mvp.databinding.ActivityRegisterPersonBinding

/** Register person (Q2): saves the name in the history and in the split. */
class RegisterPersonActivity : AppCompatActivity() {

    private lateinit var binding : ActivityRegisterPersonBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterPersonBinding.inflate( layoutInflater )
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

        binding.btBack.setOnClickListener {
            finish()
        }

    }
}

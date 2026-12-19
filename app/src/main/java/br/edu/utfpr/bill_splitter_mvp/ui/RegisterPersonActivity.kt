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
import br.edu.utfpr.bill_splitter_mvp.databinding.ActivityRegisterPersonBinding
import br.edu.utfpr.bill_splitter_mvp.model.Person

/** Register person (Q2): saves the name in the history and in the split. */
class RegisterPersonActivity : AppCompatActivity() {

    private lateinit var binding : ActivityRegisterPersonBinding
    private lateinit var database : DatabaseHandler
    private lateinit var adapter : PersonAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterPersonBinding.inflate( layoutInflater )
        setContentView( binding.root )

        // keeps the content out of the status and navigation bars and above the keyboard
        ViewCompat.setOnApplyWindowInsetsListener( binding.main ) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, maxOf(systemBars.bottom, keyboard.bottom))
            insets
        }

        database = DatabaseHandler.getInstance( this )
        adapter = PersonAdapter( this, mutableListOf() )
        binding.lvParticipants.adapter = adapter

        setButtonListener()
    }

    override fun onStart() {
        super.onStart()
        loadParticipants()
        loadSuggestions()
    }

    private fun setButtonListener() {

        binding.btBack.setOnClickListener {
            finish()
        }

        binding.btRegister.setOnClickListener {
            btRegisterOnClick()
        }

    }

    private fun btRegisterOnClick() {
        val name = binding.acName.text.toString().trim()

        if ( name.isEmpty() ) {
            Toast.makeText( this, R.string.name_required, Toast.LENGTH_SHORT ).show()
            return
        }

        // false here means the person is already in the split
        if ( !database.registerPerson( name ) ) {
            Toast.makeText( this, getString( R.string.person_already_added, name ), Toast.LENGTH_SHORT ).show()
            return
        }

        Toast.makeText( this, getString( R.string.person_registered, name ), Toast.LENGTH_SHORT ).show()
        binding.acName.text.clear()
        loadParticipants()
        loadSuggestions()
    }

    // name history (todasAsPessoas) as suggestions for the field
    private fun loadSuggestions() {
        val names = database.getAllPeople().map { it.name }
        binding.acName.setAdapter(
            ArrayAdapter( this, android.R.layout.simple_dropdown_item_1line, names )
        )
    }

    // reloads the list and the counter from the database
    private fun loadParticipants() {
        val participants : List<Person> = database.getSplitParticipants()

        adapter.clear()
        adapter.addAll( participants )

        val count = participants.size
        binding.tvParticipantsCount.text =
            if ( count == 0 ) getString( R.string.participants_count_zero )
            else resources.getQuantityString( R.plurals.participants_count, count, count )
    }
}

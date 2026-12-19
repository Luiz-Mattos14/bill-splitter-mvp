package br.edu.utfpr.bill_splitter_mvp.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import br.edu.utfpr.bill_splitter_mvp.R
import br.edu.utfpr.bill_splitter_mvp.data.DatabaseHandler
import br.edu.utfpr.bill_splitter_mvp.databinding.ActivityRegisterPersonBinding
import br.edu.utfpr.bill_splitter_mvp.ui.adapter.PersonAdapter
import br.edu.utfpr.bill_splitter_mvp.ui.adapter.SuggestionAdapter
import br.edu.utfpr.bill_splitter_mvp.model.Person

/** Register person (Q2): saves the name in the history and in the split. */
class RegisterPersonActivity : AppCompatActivity() {

    private lateinit var binding : ActivityRegisterPersonBinding
    private lateinit var database : DatabaseHandler
    private lateinit var adapter : PersonAdapter

    /**
     * Inflates the screen, applies the window insets, gets the database and creates the list adapter.
     *
     * @param savedInstanceState state saved by the system, not used here
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterPersonBinding.inflate( layoutInflater )
        setContentView( binding.root )

        // keeps the content out of the system bars and above the keyboard
        binding.main.applySystemBarsPadding( includeKeyboard = true )

        database = DatabaseHandler.getInstance( this )
        adapter = PersonAdapter( this, mutableListOf() )
        binding.lvParticipants.adapter = adapter

        setButtonListener()
    }

    /**
     * Reloads the participants and the name suggestions every time the screen comes back.
     */
    override fun onStart() {
        super.onStart()
        loadParticipants()
        loadSuggestions()
    }

    /**
     * Wires the back arrow and the Register button.
     */
    private fun setButtonListener() {

        binding.btBack.setOnClickListener {
            finish()
        }

        binding.btRegister.setOnClickListener {
            btRegisterOnClick()
        }

    }

    /**
     * Validates the typed name and saves the person. An empty name or a person already in the split only shows a message.
     */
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

    /**
     * Fills the name field with the name history as suggestions.
     */
    private fun loadSuggestions() {
        val names = database.getAllPeople().map { it.name }
        binding.acName.setAdapter(
            SuggestionAdapter( this, names ) { binding.acName.text.toString() }
        )
    }

    /**
     * Reloads the participants list and the counter from the database.
     */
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

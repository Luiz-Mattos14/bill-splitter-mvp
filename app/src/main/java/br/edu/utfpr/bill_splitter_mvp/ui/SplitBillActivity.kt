package br.edu.utfpr.bill_splitter_mvp.ui

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.edu.utfpr.bill_splitter_mvp.R
import br.edu.utfpr.bill_splitter_mvp.data.DatabaseHandler
import br.edu.utfpr.bill_splitter_mvp.databinding.ActivitySplitBillBinding
import br.edu.utfpr.bill_splitter_mvp.model.BillSplitter
import br.edu.utfpr.bill_splitter_mvp.model.Money

/** Split the bill (Q4): how much each person pays. */
class SplitBillActivity : AppCompatActivity() {

    private lateinit var binding : ActivitySplitBillBinding
    private lateinit var database : DatabaseHandler
    private lateinit var adapter : ShareAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplitBillBinding.inflate( layoutInflater )
        setContentView( binding.root )

        // keeps the content out of the status and navigation bars
        ViewCompat.setOnApplyWindowInsetsListener( binding.main ) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        database = DatabaseHandler.getInstance( this )
        adapter = ShareAdapter( this, mutableListOf() )
        binding.lvSplit.adapter = adapter

        setButtonListener()
    }

    override fun onStart() {
        super.onStart()
        showSplit()
    }

    private fun setButtonListener() {

        binding.btBack.setOnClickListener {
            finish()
        }

    }

    // calculates the split with what is in the database and fills the screen
    private fun showSplit() {
        val participants = database.getSplitParticipants()
        val expenses = database.getExpenses()

        // nothing to split yet: only a hint is shown
        if ( participants.isEmpty() || expenses.isEmpty() ) {
            binding.tvEmpty.setText( if ( participants.isEmpty() ) R.string.register_people_first else R.string.split_no_expenses )
            setContentVisible( false )
            return
        }
        setContentVisible( true )

        val shares = BillSplitter.split( participants, expenses )
        adapter.clear()
        adapter.addAll( shares )

        val count = participants.size
        val shared = BillSplitter.sharedTotal( expenses )

        binding.tvPeopleCount.text = resources.getQuantityString( R.plurals.participants_count, count, count )
        binding.tvTotal.text = getString( R.string.split_total, Money.format( BillSplitter.total( expenses ) ) )

        // "Shared: R$ 60,00 ÷ 3 people = R$ 20,00 each" only when there is a shared expense
        binding.tvSharedInfo.visibility = if ( shared > 0.0 ) View.VISIBLE else View.GONE
        binding.tvSharedInfo.text = resources.getQuantityString(
            R.plurals.split_shared_info, count, Money.format( shared ), count, Money.format( shared / count )
        )
    }

    private fun setContentVisible(visible: Boolean) {
        val content = if ( visible ) View.VISIBLE else View.GONE
        binding.cvSummary.visibility = content
        binding.tvSplitTitle.visibility = content
        binding.lvSplit.visibility = content
        binding.tvEmpty.visibility = if ( visible ) View.GONE else View.VISIBLE
    }
}

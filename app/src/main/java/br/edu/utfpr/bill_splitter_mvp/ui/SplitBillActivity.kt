package br.edu.utfpr.bill_splitter_mvp.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import br.edu.utfpr.bill_splitter_mvp.R
import br.edu.utfpr.bill_splitter_mvp.data.DatabaseHandler
import br.edu.utfpr.bill_splitter_mvp.databinding.ActivitySplitBillBinding
import br.edu.utfpr.bill_splitter_mvp.ui.adapter.ShareAdapter
import br.edu.utfpr.bill_splitter_mvp.model.BillSplitter
import br.edu.utfpr.bill_splitter_mvp.model.Money
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Split the bill (Q4): how much each person pays. */
class SplitBillActivity : AppCompatActivity() {

    private lateinit var binding : ActivitySplitBillBinding
    private lateinit var database : DatabaseHandler
    private lateinit var adapter : ShareAdapter

    /**
     * Inflates the screen, applies the window insets, gets the database and creates the list adapter.
     *
     * @param savedInstanceState state saved by the system, not used here
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplitBillBinding.inflate( layoutInflater )
        setContentView( binding.root )

        // keeps the content out of the system bars
        binding.main.applySystemBarsPadding()

        database = DatabaseHandler.getInstance( this )
        adapter = ShareAdapter( this, mutableListOf() )
        binding.lvSplit.adapter = adapter

        setButtonListener()
    }

    /**
     * Recalculates the split every time the screen comes back.
     */
    override fun onStart() {
        super.onStart()
        showSplit()
    }

    /**
     * Wires the back arrow and the New Bill button.
     */
    private fun setButtonListener() {

        binding.btBack.setOnClickListener {
            finish()
        }

        binding.btNewBill.setOnClickListener {
            btNewBillOnClick()
        }

    }

    /**
     * Asks before erasing: the people and the expenses cannot be recovered. The name history is kept.
     */
    private fun btNewBillOnClick() {
        MaterialAlertDialogBuilder( this )
            .setTitle( R.string.new_bill_confirm_title )
            .setMessage( R.string.new_bill_confirm_message )
            .setNegativeButton( R.string.cancel, null )
            .setPositiveButton( R.string.new_bill ) { _, _ ->
                database.clearBill()   // the name history is kept (suggestions)
                Toast.makeText( this, R.string.new_bill_started, Toast.LENGTH_SHORT ).show()
                showSplit()
            }
            .show()
    }

    /**
     * Calculates the split with what is in the database and fills the screen, or shows a hint when there is nothing to split.
     */
    private fun showSplit() {
        val participants = database.getSplitParticipants()
        val expenses = database.getExpenses()

        // nothing to clear when the bill is already empty
        binding.btNewBill.visibility = if ( participants.isEmpty() && expenses.isEmpty() ) View.GONE else View.VISIBLE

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

        // "R$ 60,00 ÷ 3 people = R$ 20,00 each" only when there is a shared expense
        val sharedVisibility = if ( shared > 0.0 ) View.VISIBLE else View.GONE
        binding.tvSharedLabel.visibility = sharedVisibility
        binding.tvSharedInfo.visibility = sharedVisibility
        binding.tvSharedInfo.text = resources.getQuantityString(
            R.plurals.split_shared_info, count, Money.format( shared ), count, Money.format( shared / count )
        )
    }

    /**
     * Switches between the summary with the list and the hint shown when there is nothing to split.
     *
     * @param visible true shows the summary and the list, false shows only the hint
     */
    private fun setContentVisible(visible: Boolean) {
        val content = if ( visible ) View.VISIBLE else View.GONE
        binding.cvSummary.visibility = content
        binding.tvSplitTitle.visibility = content
        binding.lvSplit.visibility = content
        binding.tvEmpty.visibility = if ( visible ) View.GONE else View.VISIBLE
    }
}

package br.edu.utfpr.bill_splitter_mvp.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import br.edu.utfpr.bill_splitter_mvp.R
import br.edu.utfpr.bill_splitter_mvp.databinding.ListElementExpenseBinding
import br.edu.utfpr.bill_splitter_mvp.model.Expense
import br.edu.utfpr.bill_splitter_mvp.model.Money
import com.google.android.material.color.MaterialColors

/** Adapter of the launched expenses list: one list_element_expense.xml row per expense. */
class ExpenseAdapter(context: Context, expenses: MutableList<Expense>) :
    ArrayAdapter<Expense>(context, 0, expenses) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // reuses the recycled row when there is one
        val binding = if (convertView != null) ListElementExpenseBinding.bind( convertView )
                      else ListElementExpenseBinding.inflate( LayoutInflater.from( context ), parent, false )

        val expense = getItem( position )!!
        val root = binding.root

        // shared: people icon and neutral amount | individual: payer name in the secondary color
        if ( expense.shared ) {
            binding.ivIconListElementExpense.setImageResource( R.drawable.ic_people )
            binding.tvDescriptionListElementExpense.text =
                if ( expense.description == null ) context.getString( R.string.shared_expense )
                else context.getString( R.string.expense_shared_with_description, expense.description )
            binding.ivIconListElementExpense.setColorFilter( MaterialColors.getColor( root, androidx.appcompat.R.attr.colorPrimary ) )
            binding.tvAmountListElementExpense.setTextColor( MaterialColors.getColor( root, com.google.android.material.R.attr.colorOnSurface ) )
        } else {
            val secondary = MaterialColors.getColor( root, com.google.android.material.R.attr.colorSecondary )
            binding.ivIconListElementExpense.setImageResource( R.drawable.ic_person )
            binding.tvDescriptionListElementExpense.text =
                if ( expense.description == null ) expense.payer
                else context.getString( R.string.expense_with_payer, expense.description, expense.payer )
            binding.ivIconListElementExpense.setColorFilter( secondary )
            binding.tvAmountListElementExpense.setTextColor( secondary )
        }
        binding.tvAmountListElementExpense.text = Money.format( expense.amount )

        return root
    }
}

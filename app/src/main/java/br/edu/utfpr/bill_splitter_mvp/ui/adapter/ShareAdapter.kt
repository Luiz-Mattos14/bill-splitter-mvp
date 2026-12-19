package br.edu.utfpr.bill_splitter_mvp.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import br.edu.utfpr.bill_splitter_mvp.R
import br.edu.utfpr.bill_splitter_mvp.databinding.ListElementShareBinding
import br.edu.utfpr.bill_splitter_mvp.model.Money
import br.edu.utfpr.bill_splitter_mvp.model.Share
import com.google.android.material.color.MaterialColors

/**
 * Adapter of the split list: one list_element_share.xml row per person.
 *
 * @param context screen that shows the list
 * @param shares how much each person pays
 */
class ShareAdapter(context: Context, shares: MutableList<Share>) :
    ArrayAdapter<Share>(context, 0, shares) {

    /**
     * Builds one row: initials, name, amount and, for who has individual expenses, the amber highlight.
     *
     * @param position index of the person in the list
     * @param convertView recycled row, or null
     * @param parent the list that will hold the row
     * @return the row view
     */
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // reuses the recycled row when there is one
        val binding = if (convertView != null) ListElementShareBinding.bind( convertView )
                      else ListElementShareBinding.inflate( LayoutInflater.from( context ), parent, false )

        val share = getItem( position )!!
        val root = binding.root

        binding.tvInitialsListElementShare.text = initialsOf( share.name )
        binding.tvNameListElementShare.text = share.name
        binding.tvAmountListElementShare.text = Money.format( share.amount )

        // who has individual expenses is highlighted in the secondary color
        val hasIndividual = share.individual > 0.0
        val color = if ( hasIndividual ) MaterialColors.getColor( root, com.google.android.material.R.attr.colorSecondary )
                    else MaterialColors.getColor( root, androidx.appcompat.R.attr.colorPrimary )

        binding.tvInitialsListElementShare.setBackgroundResource( if ( hasIndividual ) R.drawable.bg_avatar_amber else R.drawable.bg_avatar )
        binding.tvInitialsListElementShare.setTextColor( color )
        binding.tvAmountListElementShare.setTextColor(
            if ( hasIndividual ) color else MaterialColors.getColor( root, com.google.android.material.R.attr.colorOnSurface )
        )

        binding.tvIncludesListElementShare.visibility = if ( hasIndividual ) View.VISIBLE else View.GONE
        binding.tvIncludesListElementShare.text = context.getString( R.string.split_includes, Money.format( share.individual ) )

        return root
    }

    /**
     * First letter of the first and of the last word, for example "Maria da Silva" -> "MS".
     *
     * @param name person name
     * @return up to two uppercase letters
     */
    private fun initialsOf(name: String): String {
        val words = name.trim().split( Regex( "\\s+" ) )
        val first = words.first().take( 1 )
        val last = if ( words.size > 1 ) words.last().take( 1 ) else ""
        return ( first + last ).uppercase()
    }
}

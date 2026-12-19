package br.edu.utfpr.bill_splitter_mvp.ui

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

/** Adapter of the split list: one list_element_share.xml row per person. */
class ShareAdapter(context: Context, shares: MutableList<Share>) :
    ArrayAdapter<Share>(context, 0, shares) {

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
}

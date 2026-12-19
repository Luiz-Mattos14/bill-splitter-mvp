package br.edu.utfpr.bill_splitter_mvp.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import br.edu.utfpr.bill_splitter_mvp.R
import br.edu.utfpr.bill_splitter_mvp.databinding.ListElementBinding
import br.edu.utfpr.bill_splitter_mvp.model.Person
import com.google.android.material.color.MaterialColors

/** Adapter of the participants list: one list_element.xml row per person. */
class PersonAdapter(context: Context, people: MutableList<Person>) :
    ArrayAdapter<Person>(context, 0, people) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // reuses the recycled row when there is one
        val binding = if (convertView != null) ListElementBinding.bind( convertView )
                      else ListElementBinding.inflate( LayoutInflater.from( context ), parent, false )

        val person = getItem( position )!!
        binding.tvNameListElement.text = person.name
        binding.tvInitialsListElement.text = initialsOf( person.name )

        // avatars alternate between teal and amber (like the prototype)
        val amber = position % 2 == 1
        binding.tvInitialsListElement.setBackgroundResource( if ( amber ) R.drawable.bg_avatar_amber else R.drawable.bg_avatar )
        binding.tvInitialsListElement.setTextColor(
            MaterialColors.getColor( binding.root,
                if ( amber ) com.google.android.material.R.attr.colorSecondary else androidx.appcompat.R.attr.colorPrimary )
        )

        return binding.root
    }
}

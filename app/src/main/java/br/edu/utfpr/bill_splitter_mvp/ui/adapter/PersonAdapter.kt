package br.edu.utfpr.bill_splitter_mvp.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import br.edu.utfpr.bill_splitter_mvp.R
import br.edu.utfpr.bill_splitter_mvp.databinding.ListElementBinding
import br.edu.utfpr.bill_splitter_mvp.model.Person
import com.google.android.material.color.MaterialColors

/**
 * Adapter of the participants list: one list_element.xml row per person.
 *
 * @param context screen that shows the list
 * @param people people to show
 */
class PersonAdapter(context: Context, people: MutableList<Person>) :
    ArrayAdapter<Person>(context, 0, people) {

    /**
     * Builds one row: user icon and name, with the avatar alternating between teal and amber.
     *
     * @param position index of the person in the list
     * @param convertView recycled row, or null
     * @param parent the list that will hold the row
     * @return the row view
     */
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // reuses the recycled row when there is one
        val binding = if (convertView != null) ListElementBinding.bind( convertView )
                      else ListElementBinding.inflate( LayoutInflater.from( context ), parent, false )

        val person = getItem( position )!!
        binding.tvNameListElement.text = person.name

        // avatars alternate between teal and amber (like the prototype)
        val amber = position % 2 == 1
        binding.ivPersonListElement.setBackgroundResource( if ( amber ) R.drawable.bg_avatar_amber else R.drawable.bg_avatar )
        binding.ivPersonListElement.setColorFilter(
            MaterialColors.getColor( binding.root,
                if ( amber ) com.google.android.material.R.attr.colorSecondary else androidx.appcompat.R.attr.colorPrimary )
        )

        return binding.root
    }
}

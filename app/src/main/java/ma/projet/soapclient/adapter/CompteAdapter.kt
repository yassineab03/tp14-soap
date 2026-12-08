package ma.projet.soapclient.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ma.projet.soapclient.R
import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.beans.TypeCompte
import java.text.DateFormat
import java.text.NumberFormat

class CompteAdapter(private val supprimer: (Compte) -> Unit) :
    ListAdapter<Compte, CompteAdapter.CompteViewHolder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompteViewHolder {
        val vue = LayoutInflater.from(parent.context).inflate(R.layout.item_compte, parent, false)
        return CompteViewHolder(vue)
    }

    override fun onBindViewHolder(holder: CompteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CompteViewHolder(vue: View) : RecyclerView.ViewHolder(vue) {
        private val id = vue.findViewById<TextView>(R.id.textId)
        private val solde = vue.findViewById<TextView>(R.id.textSolde)
        private val type = vue.findViewById<TextView>(R.id.textType)
        private val date = vue.findViewById<TextView>(R.id.textDate)
        private val suppression = vue.findViewById<Button>(R.id.btnDelete)

        fun bind(compte: Compte) {
            id.text = "Compte n° ${compte.id}"
            solde.text = "Solde : ${NumberFormat.getNumberInstance().format(compte.solde)}"
            type.text = if (compte.type == TypeCompte.COURANT) "Courant" else "Épargne"
            date.text = DateFormat.getDateInstance().format(compte.dateCreation)
            suppression.setOnClickListener { supprimer(compte) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<Compte>() {
        override fun areItemsTheSame(oldItem: Compte, newItem: Compte) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Compte, newItem: Compte) = oldItem == newItem
    }
}

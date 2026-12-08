package ma.projet.soapclient

import android.os.Bundle
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import ma.projet.soapclient.adapter.CompteAdapter
import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.beans.TypeCompte
import ma.projet.soapclient.ws.Service
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private val service = Service()
    private val reseau = Executors.newSingleThreadExecutor()
    private val adapter = CompteAdapter(::confirmerSuppression)
    private lateinit var statut: TextView
    private lateinit var ajouter: Button
    private lateinit var actualiser: Button
    private var occupe = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        statut = findViewById(R.id.status)
        ajouter = findViewById(R.id.fabAdd)
        actualiser = findViewById(R.id.refresh)
        findViewById<RecyclerView>(R.id.recyclerView).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
        ajouter.setOnClickListener { afficherFormulaire() }
        actualiser.setOnClickListener { charger() }
        charger()
    }

    private fun afficherFormulaire() {
        val vue = layoutInflater.inflate(R.layout.popup, null)
        val champ = vue.findViewById<TextInputEditText>(R.id.etSolde)
        val types = vue.findViewById<RadioGroup>(R.id.typeGroup)
        val dialogue = MaterialAlertDialogBuilder(this)
            .setTitle("Ajouter un compte")
            .setView(vue)
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Ajouter", null)
            .show()

        dialogue.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val solde = champ.text.toString().trim().replace(',', '.').toDoubleOrNull()
            if (solde == null || !solde.isFinite()) {
                champ.error = "Saisis un solde valide"
                return@setOnClickListener
            }
            val type = if (types.checkedRadioButtonId == R.id.radioEpargne) {
                TypeCompte.EPARGNE
            } else {
                TypeCompte.COURANT
            }
            dialogue.dismiss()
            charger { service.createCompte(solde, type) }
        }
    }

    private fun confirmerSuppression(compte: Compte) {
        val id = compte.id ?: return
        if (occupe) return
        MaterialAlertDialogBuilder(this)
            .setTitle("Supprimer le compte n° $id ?")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Supprimer") { _, _ ->
                charger { check(service.deleteCompte(id)) { "Ce compte est introuvable" } }
            }
            .show()
    }

    private fun charger(operation: () -> Unit = {}) {
        if (occupe) return
        occupe = true
        ajouter.isEnabled = false
        actualiser.isEnabled = false
        statut.text = "Chargement…"
        reseau.execute {
            val resultat = runCatching {
                operation()
                service.getComptes()
            }
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                occupe = false
                ajouter.isEnabled = true
                actualiser.isEnabled = true
                resultat.onSuccess { comptes ->
                    adapter.submitList(comptes)
                    statut.text = if (comptes.isEmpty()) "Aucun compte enregistré" else ""
                }.onFailure { erreur ->
                    statut.text = "Échec de la requête SOAP. ${erreur.localizedMessage.orEmpty()}"
                }
            }
        }
    }

    override fun onDestroy() {
        reseau.shutdownNow()
        super.onDestroy()
    }
}

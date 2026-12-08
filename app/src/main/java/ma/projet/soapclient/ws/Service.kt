package ma.projet.soapclient.ws

import ma.projet.soapclient.BuildConfig
import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.beans.TypeCompte
import org.ksoap2.SoapEnvelope
import org.ksoap2.SoapFault
import org.ksoap2.serialization.SoapObject
import org.ksoap2.serialization.SoapSerializationEnvelope
import org.ksoap2.transport.HttpTransportSE
import java.text.SimpleDateFormat
import java.util.Locale

class Service {
    private val namespace = "http://ws.demo.example.com/"

    fun getComptes(): List<Compte> {
        val response = appeler("getComptes")
        return List(response.propertyCount) { index ->
            lireCompte(response.getProperty(index) as SoapObject)
        }
    }

    fun createCompte(solde: Double, type: TypeCompte): Compte {
        val response = appeler("createCompte") {
            addProperty("solde", solde.toString())
            addProperty("type", type.name)
        }
        return lireCompte(response.getProperty("return") as SoapObject)
    }

    fun deleteCompte(id: Long): Boolean =
        appeler("deleteCompte") { addProperty("id", id.toString()) }
            .getPropertyAsString("return").let { it == "true" || it == "1" }

    private fun appeler(operation: String, params: SoapObject.() -> Unit = {}): SoapObject {
        val request = SoapObject(namespace, operation).apply(params)
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            implicitTypes = true
            setAddAdornments(false)
            setOutputSoapObject(request)
        }
        HttpTransportSE(BuildConfig.SOAP_URL, 8000).call("", envelope)
        val body = envelope.bodyIn
        if (body is SoapFault) throw body
        return body as? SoapObject ?: error("Réponse SOAP invalide")
    }

    private fun lireCompte(compte: SoapObject) = Compte(
        id = compte.getPropertyAsString("id").toLong(),
        solde = compte.getPropertyAsString("solde").toDouble(),
        dateCreation = requireNotNull(SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)
            .parse(compte.getPropertyAsString("dateCreation"))),
        type = TypeCompte.valueOf(compte.getPropertyAsString("type"))
    )
}

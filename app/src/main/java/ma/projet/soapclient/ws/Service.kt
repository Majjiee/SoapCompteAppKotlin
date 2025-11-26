package ma.projet.soapclient.ws

import android.util.Log
import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.beans.TypeCompte
import org.ksoap2.SoapEnvelope
import org.ksoap2.serialization.SoapObject
import org.ksoap2.serialization.SoapPrimitive
import org.ksoap2.serialization.SoapSerializationEnvelope
import org.ksoap2.transport.HttpTransportSE
import java.text.SimpleDateFormat
import java.util.*

class Service {
    companion object {
        private const val TAG = "SoapService"
        private const val NAMESPACE = "http://ws.Cxf.demo.example.com/"
        private const val URL = "http://10.0.2.2:8080/services/banque"
        private const val TIMEOUT = 30000
    }

    /**
     * Récupère la liste des comptes via le service SOAP.
     */
    fun getComptes(): List<Compte> {
        Log.d(TAG, "=== Début getComptes ===")
        val comptes = mutableListOf<Compte>()

        try {
            val request = SoapObject(NAMESPACE, "getComptes")

            val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
                dotNet = false
                setOutputSoapObject(request)
            }

            val transport = HttpTransportSE(URL, TIMEOUT).apply {
                debug = true
            }

            Log.d(TAG, "Envoi vers: $URL")
            // SOAPAction vide
            transport.call("", envelope)

            Log.d(TAG, "=== REQUEST ===")
            Log.d(TAG, transport.requestDump ?: "null")
            Log.d(TAG, "=== RESPONSE ===")
            Log.d(TAG, transport.responseDump ?: "null")

            val response = envelope.response
            Log.d(TAG, "Type réponse: ${response?.javaClass?.simpleName}")

            when (response) {
                is SoapObject -> {
                    Log.d(TAG, "SoapObject: ${response.propertyCount} propriétés")
                    for (i in 0 until response.propertyCount) {
                        try {
                            val prop = response.getProperty(i)
                            if (prop is SoapObject) {
                                val compte = parseCompte(prop)
                                comptes.add(compte)
                                Log.d(TAG, "✓ Compte ${compte.id} ajouté")
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Erreur propriété $i", e)
                        }
                    }
                }
                is Vector<*> -> {
                    response.forEach { item ->
                        if (item is SoapObject) {
                            comptes.add(parseCompte(item))
                        }
                    }
                }
            }

            Log.d(TAG, "✓ ${comptes.size} comptes récupérés")

        } catch (e: Exception) {
            Log.e(TAG, "❌ ERREUR getComptes", e)
            Log.e(TAG, "Message: ${e.message}")
            e.printStackTrace()
        }

        return comptes
    }

    /**
     * Crée un nouveau compte via le service SOAP.
     * VERSION COMPATIBLE: Envoie les paramètres en String
     */
    fun createCompte(solde: Double, type: TypeCompte): Boolean {
        Log.d(TAG, "=== Début createCompte ===")
        Log.d(TAG, "solde=$solde, type=$type")

        return try {
            val request = SoapObject(NAMESPACE, "createCompte")

            // ASTUCE: Convertir en String pour éviter les problèmes de sérialisation
            request.addProperty("arg0", solde.toString())
            request.addProperty("arg1", type.name)

            Log.d(TAG, "Request: $request")

            val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
                dotNet = false
                setOutputSoapObject(request)
            }

            val transport = HttpTransportSE(URL, TIMEOUT).apply {
                debug = true
            }

            Log.d(TAG, "Envoi createCompte...")
            transport.call("", envelope)

            Log.d(TAG, "=== REQUEST ===")
            Log.d(TAG, transport.requestDump ?: "null")
            Log.d(TAG, "=== RESPONSE ===")
            Log.d(TAG, transport.responseDump ?: "null")

            Log.d(TAG, "✓ Compte créé avec succès")
            true

        } catch (e: Exception) {
            Log.e(TAG, "❌ ERREUR createCompte", e)
            Log.e(TAG, "Message: ${e.message}")
            e.printStackTrace()
            false
        }
    }

    /**
     * Supprime un compte en fonction de son ID via le service SOAP.
     */
    fun deleteCompte(id: Long): Boolean {
        Log.d(TAG, "=== Début deleteCompte ===")
        Log.d(TAG, "ID=$id")

        return try {
            val request = SoapObject(NAMESPACE, "deleteCompte")

            // Utiliser "arg0" si le nom du paramètre n'est pas défini
            request.addProperty("arg0", id.toString())

            val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
                dotNet = false
                setOutputSoapObject(request)
            }

            val transport = HttpTransportSE(URL, TIMEOUT).apply {
                debug = true
            }

            Log.d(TAG, "Envoi deleteCompte...")
            transport.call("", envelope)

            Log.d(TAG, "=== REQUEST ===")
            Log.d(TAG, transport.requestDump ?: "null")
            Log.d(TAG, "=== RESPONSE ===")
            Log.d(TAG, transport.responseDump ?: "null")

            val response = envelope.response
            Log.d(TAG, "Réponse: $response")

            when (response) {
                is SoapPrimitive -> response.toString().toBoolean()
                is Boolean -> response
                else -> true
            }

        } catch (e: Exception) {
            Log.e(TAG, "❌ ERREUR deleteCompte", e)
            Log.e(TAG, "Message: ${e.message}")
            e.printStackTrace()
            false
        }
    }

    private fun parseCompte(soapCompte: SoapObject): Compte {
        val id = getPropertySafely(soapCompte, "id")?.toLongOrNull()
        val solde = getPropertySafely(soapCompte, "solde")?.toDoubleOrNull() ?: 0.0
        val typeStr = getPropertySafely(soapCompte, "type") ?: "COURANT"
        val dateStr = getPropertySafely(soapCompte, "dateCreation")

        val dateCreation = parseDateString(dateStr)
        val type = try {
            TypeCompte.valueOf(typeStr)
        } catch (e: Exception) {
            TypeCompte.COURANT
        }

        return Compte(id, solde, dateCreation, type)
    }

    private fun getPropertySafely(soapObject: SoapObject, propertyName: String): String? {
        return try {
            if (soapObject.hasProperty(propertyName)) {
                soapObject.getProperty(propertyName)?.toString()
            } else null
        } catch (e: Exception) {
            null
        }
    }

    private fun parseDateString(dateStr: String?): Date {
        if (dateStr.isNullOrBlank()) return Date()

        val formats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd"
        )

        for (format in formats) {
            try {
                return SimpleDateFormat(format, Locale.getDefault()).parse(dateStr) ?: Date()
            } catch (e: Exception) {
                continue
            }
        }

        return Date()
    }
}
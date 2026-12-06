package com.grupo2.rositaferreapp.datos.remote.dto

import com.grupo2.rositaferreapp.R
import com.grupo2.rositaferreapp.datos.Producto

data class ProductoDto(
    val id: Any?,
    val sku: String?,
    val nombre: String?,
    val marca: String?,
    val subtituloMarca: String?,
    val categoria: String?,
    val precio: Double?,
    val precioAnterior: Double?,
    val detalleExtra: String?,
    val etiqueta: String?,
    val esEtiquetaNaranja: Boolean?,
    val stock: Int?,
    val descripcion: String?,
    val incluyeCaja: List<String>?
) {
    fun toDomain(): Producto {
        val idNumerico = when (id) {
            is Number -> id.toInt()
            is String -> id.filter { it.isDigit() }.toIntOrNull() ?: id.hashCode()
            else -> 0
        }

        // Mapea el SKU de DynamoDB con tus imágenes locales en res/drawable
        val imagenLocal = when (sku?.uppercase()) {
            "HER-001" -> R.drawable.prod_taladro
            "CON-014" -> R.drawable.cemento // cámbialo por tu drawable de cemento si tiene otro nombre
            "GAS-008" -> R.drawable.tubo // cámbialo por tu drawable de tubo
            "HER-022" -> R.drawable.amoladora // cámbialo por tu drawable de amoladora
            "CON-031" -> R.drawable.fierro
            "ELE-019" -> R.drawable.cable
            "PIN-004" -> R.drawable.vencedor
            else -> R.drawable.ferreteriarosita
        }

        return Producto(
            id = idNumerico,
            sku = sku.orEmpty(),
            nombre = nombre.orEmpty(),
            categoria = categoria.orEmpty(),
            marca = marca.orEmpty(),
            subtituloMarca = subtituloMarca.orEmpty(),
            precio = precio ?: 0.0,
            precioAnterior = precioAnterior,
            detalleExtra = detalleExtra.orEmpty(),
            etiqueta = etiqueta.orEmpty(),
            esEtiquetaNaranja = esEtiquetaNaranja ?: false,
            stock = stock ?: 0,
            imagenId = imagenLocal,
            descripcion = descripcion.orEmpty(),
            incluyeCaja = incluyeCaja ?: listOf(
                "1 Producto original sellado de fábrica",
                "Manual de usuario y garantía oficial"
            )
        )
    }
}
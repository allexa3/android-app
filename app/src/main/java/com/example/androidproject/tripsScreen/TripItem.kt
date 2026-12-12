package com.example.androidproject.tripsScreen

import androidx.annotation.DrawableRes
import com.example.androidproject.R

data class TripItem(
    val id: Int,
    val title: String,
    val price: String,
    val description: String,
    val fullDescription: String = description,
    @DrawableRes val imageRes: Int
)

val defaultTrips = listOf(
    TripItem(
        id = 1,
        title = "Barcelona, 3 nights",
        price = "300 EUR",
        description = "Barcelona has many venues for live music and theatre, including the world-renowned Gran Teatre del Liceu opera",
        fullDescription = "Barcelona has many venues for live music and theatre, including the world-renowned Gran Teatre del Liceu opera house, the Teatre Nacional de Catalunya, the Teatre Lliure and the Palau de la Música Catalana concert hall. Barcelona also is home to the Barcelona and Catalonia National Symphonic Orchestra (Orquestra Simfònica de Barcelona i Nacional de Catalunya, usually known as OBC), the largest symphonic orchestra in Catalonia.",
        imageRes = R.drawable.img_barcelona
    ),
    TripItem(
        id = 2,
        title = "Maldive, 7 nights",
        price = "1050 EUR",
        description = "The first Maldivians did not leave any archaeological artifacts. Their buildings were probably built of wood, palm",
        fullDescription = "The first Maldivians did not leave any archaeological artifacts. Their buildings were probably built of wood, palm fronds and other perishable materials, which would have quickly decayed in the salt and wind of the tropical climate. Moreover, chiefs or headmen did not reside in elaborate stone palaces, nor did their religion require the construction of large temples or compounds.",
        imageRes = R.drawable.img_maldives
    ),
    TripItem(
        id = 3,
        title = "Thailand, 10 nights",
        price = "890 EUR",
        description = "Thailand is a Southeast Asian country known for tropical beaches, opulent royal palaces, ancient ruins, and ornate temples displaying figures of Buddha.",
        fullDescription = "Thailand is a Southeast Asian country known for tropical beaches, opulent royal palaces, ancient ruins, and ornate temples displaying figures of Buddha. In Bangkok, an ultramodern cityscape rises next to quiet canalside communities and the iconic temples of Wat Arun, Wat Pho and the Emerald Buddha Temple (Wat Phra Kaew).",
        imageRes = R.drawable.img_thailand
    )
)
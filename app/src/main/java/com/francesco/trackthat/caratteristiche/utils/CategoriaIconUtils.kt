package com.francesco.trackthat.caratteristiche.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Converte il nome di un'icona in un ImageVector
 * @param iconName Nome dell'icona da convertire
 * @return ImageVector corrispondente al nome fornito, o ShoppingCart come fallback
 */
fun iconNameToImage(iconName: String): ImageVector =
    when (iconName) {
        "Fastfood" -> Icons.Default.Fastfood
        "Savings" -> Icons.Default.Savings
        "School" -> Icons.Default.School
        "Favorite" -> Icons.Default.Favorite
        "Home" -> Icons.Default.Home
        "CarRental" -> Icons.Default.CarRental
        "Flight" -> Icons.Default.Flight
        "FitnessCenter" -> Icons.Default.FitnessCenter
        "LocalDrink" -> Icons.Default.LocalDrink
        "LocalGasStation" -> Icons.Default.LocalGasStation
        "LocalHospital" -> Icons.Default.LocalHospital
        "LocalPharmacy" -> Icons.Default.LocalPharmacy
        "Movie" -> Icons.Default.Movie
        "MusicNote" -> Icons.Default.MusicNote
        "Pets" -> Icons.Default.Pets
        "DirectionsBus" -> Icons.Default.DirectionsBus
        "ElectricBolt" -> Icons.Default.ElectricBolt
        "Checkroom" -> Icons.Default.Checkroom
        "AccountBalance" -> Icons.Default.AccountBalance
        "CreditCard" -> Icons.Default.CreditCard
        "Restaurant" -> Icons.Default.Restaurant
        "Coffee" -> Icons.Default.Coffee
        "LocalGroceryStore" -> Icons.Default.LocalGroceryStore
        "Build" -> Icons.Default.Build
        "Phone" -> Icons.Default.Phone
        else -> Icons.Default.ShoppingCart
    }

/**
 * Converte un ImageVector nel nome dell'icona corrispondente
 * @param image ImageVector da convertire
 * @return Nome dell'icona come stringa, o "ShoppingCart" come fallback
 */
fun imageToIconName(image: ImageVector): String =
    when (image) {
        Icons.Default.Fastfood -> "Fastfood"
        Icons.Default.Savings -> "Savings"
        Icons.Default.School -> "School"
        Icons.Default.Favorite -> "Favorite"
        Icons.Default.Home -> "Home"
        Icons.Default.CarRental -> "CarRental"
        Icons.Default.Flight -> "Flight"
        Icons.Default.FitnessCenter -> "FitnessCenter"
        Icons.Default.LocalDrink -> "LocalDrink"
        Icons.Default.LocalGasStation -> "LocalGasStation"
        Icons.Default.LocalHospital -> "LocalHospital"
        Icons.Default.LocalPharmacy -> "LocalPharmacy"
        Icons.Default.Movie -> "Movie"
        Icons.Default.MusicNote -> "MusicNote"
        Icons.Default.Pets -> "Pets"
        Icons.Default.DirectionsBus -> "DirectionsBus"
        Icons.Default.ElectricBolt -> "ElectricBolt"
        Icons.Default.Checkroom -> "Checkroom"
        Icons.Default.AccountBalance -> "AccountBalance"
        Icons.Default.CreditCard -> "CreditCard"
        Icons.Default.Restaurant -> "Restaurant"
        Icons.Default.Coffee -> "Coffee"
        Icons.Default.LocalGroceryStore -> "LocalGroceryStore"
        Icons.Default.Build -> "Build"
        Icons.Default.Phone -> "Phone"
        else -> "ShoppingCart"
    }

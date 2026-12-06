/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

data class WeatherCity(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val aliases: List<String> = emptyList(),
)

/** Offline city list so the weather picker works even when geocoding is unreachable. */
object WeatherCities {
    val all: List<WeatherCity> = listOf(
        city("Algiers", "Algeria", 36.7538, 3.0588, "الجزائر", "Alger"),
        city("Oran", "Algeria", 35.6971, -0.6308, "وهران"),
        city("Constantine", "Algeria", 36.3650, 6.6147, "قسنطينة"),
        city("Annaba", "Algeria", 36.9000, 7.7667, "عنابة"),
        city("Blida", "Algeria", 36.4700, 2.8300, "البليدة"),
        city("Batna", "Algeria", 35.5550, 6.1741, "باتنة"),
        city("Setif", "Algeria", 36.1911, 5.4137, "سطيف"),
        city("Tlemcen", "Algeria", 34.8783, -1.3150, "تلمسان"),
        city("Bejaia", "Algeria", 36.7500, 5.0667, "بجاية"),
        city("Tizi Ouzou", "Algeria", 36.7118, 4.0435, "تيزي وزو"),
        city("Djelfa", "Algeria", 34.6667, 3.2500, "الجلفة"),
        city("Biskra", "Algeria", 34.8500, 5.7333, "بسكرة"),
        city("Tiaret", "Algeria", 35.3711, 1.3170, "تيارت"),
        city("Jijel", "Algeria", 36.8200, 5.7667, "جيجل"),
        city("Skikda", "Algeria", 36.8761, 6.9094, "سكيكدة"),
        city("Chlef", "Algeria", 36.1647, 1.3317, "الشلف"),
        city("Mostaganem", "Algeria", 35.9315, 0.0892, "مستغانم"),
        city("El Oued", "Algeria", 33.3683, 6.8674, "الوادي"),
        city("Ouargla", "Algeria", 31.9500, 5.3167, "ورقلة"),
        city("Ghardaia", "Algeria", 32.4900, 3.6700, "غرداية"),
        city("Adrar", "Algeria", 27.8743, -0.2939, "أدرار"),
        city("Tamanrasset", "Algeria", 22.7850, 5.5228, "تمنراست"),
        city("Laghouat", "Algeria", 33.8000, 2.8650, "الأغواط"),
        city("Medea", "Algeria", 36.2675, 2.7500, "المدية"),
        city("Mascara", "Algeria", 35.3975, 0.1400, "معسكر"),
        city("Relizane", "Algeria", 35.7372, 0.5556, "غليزان"),
        city("Saida", "Algeria", 34.8303, 0.1517, "سعيدة"),
        city("Sidi Bel Abbes", "Algeria", 35.1878, -0.6308, "سيدي بلعباس"),
        city("Ain Defla", "Algeria", 36.2639, 1.9678, "عين الدفلى"),
        city("Bouira", "Algeria", 36.3740, 3.9020, "البويرة"),
        city("Boumerdes", "Algeria", 36.7667, 3.4772, "بومرداس"),
        city("Tipaza", "Algeria", 36.5894, 2.4481, "تيبازة"),
        city("Ain Temouchent", "Algeria", 35.2975, -1.1400, "عين تموشنت"),
        city("Khenchela", "Algeria", 35.4358, 7.1433, "خنشلة"),
        city("Souk Ahras", "Algeria", 36.2864, 7.9511, "سوق أهراس"),
        city("Tebessa", "Algeria", 35.4042, 8.1244, "تبسة"),
        city("Mila", "Algeria", 36.4500, 6.2644, "ميلة"),
        city("Guelma", "Algeria", 36.4622, 7.4261, "قالمة"),
        city("El Tarf", "Algeria", 36.7672, 8.3138, "الطارف"),
        city("Illizi", "Algeria", 26.4833, 8.4667, "إليزي"),
        city("Tindouf", "Algeria", 27.6742, -8.1478, "تندوف"),
        city("Bechar", "Algeria", 31.6167, -2.2167, "بشار"),
        city("El Bayadh", "Algeria", 33.6800, 1.0200, "البيض"),
        city("Naama", "Algeria", 33.2667, -0.3167, "النعامة"),
        city("Cairo", "Egypt", 30.0444, 31.2357, "القاهرة"),
        city("Alexandria", "Egypt", 31.2001, 29.9187, "الإسكندرية"),
        city("Riyadh", "Saudi Arabia", 24.7136, 46.6753, "الرياض"),
        city("Jeddah", "Saudi Arabia", 21.4858, 39.1925, "جدة"),
        city("Mecca", "Saudi Arabia", 21.3891, 39.8579, "مكة"),
        city("Medina", "Saudi Arabia", 24.5247, 39.5692, "المدينة"),
        city("Dubai", "United Arab Emirates", 25.2048, 55.2708, "دبي"),
        city("Abu Dhabi", "United Arab Emirates", 24.4539, 54.3773, "أبو ظبي"),
        city("Doha", "Qatar", 25.2854, 51.5310, "الدوحة"),
        city("Kuwait City", "Kuwait", 29.3759, 47.9774, "الكويت"),
        city("Manama", "Bahrain", 26.2285, 50.5860, "المنامة"),
        city("Muscat", "Oman", 23.5880, 58.3829, "مسقط"),
        city("Amman", "Jordan", 31.9539, 35.9106, "عمّان"),
        city("Beirut", "Lebanon", 33.8938, 35.5018, "بيروت"),
        city("Damascus", "Syria", 33.5138, 36.2765, "دمشق"),
        city("Baghdad", "Iraq", 33.3152, 44.3661, "بغداد"),
        city("Tunis", "Tunisia", 36.8065, 10.1815, "تونس"),
        city("Rabat", "Morocco", 34.0209, -6.8416, "الرباط"),
        city("Casablanca", "Morocco", 33.5731, -7.5898, "الدار البيضاء"),
        city("Marrakech", "Morocco", 31.6295, -7.9811, "مراكش"),
        city("Tripoli", "Libya", 32.8872, 13.1913, "طرابلس"),
        city("Benghazi", "Libya", 32.1167, 20.0667, "بنغازي"),
        city("Khartoum", "Sudan", 15.5007, 32.5599, "الخرطوم"),
        city("Istanbul", "Turkey", 41.0082, 28.9784, "إسطنبول"),
        city("Paris", "France", 48.8566, 2.3522, "باريس"),
        city("Marseille", "France", 43.2965, 5.3698, "مرسيليا"),
        city("Lyon", "France", 45.7640, 4.8357, "ليون"),
        city("London", "United Kingdom", 51.5074, -0.1278, "لندن"),
        city("New York", "United States", 40.7128, -74.0060, "نيويورك"),
        city("Montreal", "Canada", 45.5017, -73.5673, "مونتريال"),
        city("Brussels", "Belgium", 50.8503, 4.3517, "بروكسل"),
        city("Berlin", "Germany", 52.5200, 13.4050, "برلين"),
        city("Madrid", "Spain", 40.4168, -3.7038, "مدريد"),
        city("Rome", "Italy", 41.9028, 12.4964, "روما"),
        city("Toronto", "Canada", 43.6532, -79.3832, "تورونتو"),
    )

    fun search(query: String): List<WeatherCity> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return all.filter { city ->
            city.name.lowercase().contains(q) ||
                city.country.lowercase().contains(q) ||
                city.aliases.any { it.lowercase().contains(q) }
        }.take(8)
    }

    private fun city(
        name: String,
        country: String,
        latitude: Double,
        longitude: Double,
        vararg aliases: String,
    ) = WeatherCity(name, country, latitude, longitude, aliases.toList())
}

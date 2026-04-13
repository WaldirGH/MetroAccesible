package com.example.metroaccesible.data.repository

import com.example.metroaccesible.data.model.Estacion

object EstacionesRepository {

    val estaciones = listOf(
        Estacion("Villa El Salvador", -12.206905923104754, -76.93340233981871),
        Estacion("Parque Industrial", -12.216031885217598, -76.94167969230045),
        Estacion("Pumacahua", -12.18193929499179, -76.94687915871502),
        Estacion("Villa María", -12.169060848323236, -76.9503626602296),
        Estacion("María Auxiliadora", -12.16072982722137, -76.95655146808241),
        Estacion("San Juan", -12.156484243917282, -76.96568645134114),
        Estacion("Atocongo", -12.150767348414677, -76.97950434964486),
        Estacion("Jorge Chávez", -12.142498312806216, -76.99099408723409),
        Estacion("Ayacucho", -12.134681214091806, -76.9969725759415),
        Estacion("Cabitos", -12.127216353174319, -77.00039596007177),
        Estacion("Angamos", -12.110303297009494, -77.00035723357465),
        Estacion("San Borja Sur", -12.100679893108634, -77.00183120827845),
        Estacion("La Cultura", -12.086806724074357, -77.00379138984897),
        Estacion("Arriola", -12.074880479281049, -77.01108627658542),
        Estacion("Gamarra", -12.065687892994664, -77.0122757438852),
        Estacion("Miguel Grau", -12.054193673031161, -77.01281887337326),
        Estacion("El Ángel", -12.046059615236233, -77.009815585643),
        Estacion("Presbítero Maestro", -12.041581194310726, -77.01170086847033),
        Estacion("Caja de Agua", -12.027834376047489, -77.01121564173538),
        Estacion("Pirámide del Sol", -12.018258025365455, -77.00288442078697),
        Estacion("Los Jardines", -12.006942743276214, -77.00543619741195),
        Estacion("Los Postes", -11.99611194445922, -77.00990406590692),
        Estacion("San Carlos", -11.985133226423596, -77.00687261639959),
        Estacion("San Martín", -11.974572250861637, -76.99993041939346),
        Estacion("Santa Rosa", -11.96802084481508, -76.99349025429046),
        Estacion("Bayóvar", -11.959759458293396, -76.9874659347093)
    )

    fun obtenerNombres(): List<String> {
        return estaciones.map { it.nombre }
    }

    fun obtenerPorNombre(nombre: String): Estacion? {
        return estaciones.find {
            it.nombre.trim().equals(nombre.trim(), ignoreCase = true)
        }
    }
}
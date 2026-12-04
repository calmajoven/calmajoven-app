package ec.edu.puce.calmajoven.data.ml

/**
 * El modelo base de ML Kit responde en inglés. Este diccionario local cubre las etiquetas que
 * más aparecen en casa, el aula o la calle; así no se descarga un modelo de traducción ni se
 * usa la red. Una etiqueta sin traducción se muestra tal cual en lugar de ocultarse.
 */
internal object EtiquetasEnEspanol {

    fun traducir(etiqueta: String): String = DICCIONARIO[etiqueta.lowercase()] ?: etiqueta

    private val DICCIONARIO = mapOf(
        // Hogar y muebles
        "furniture" to "Muebles", "table" to "Mesa", "chair" to "Silla", "couch" to "Sofá",
        "bed" to "Cama", "desk" to "Escritorio", "shelf" to "Repisa", "cabinetry" to "Gabinete",
        "lamp" to "Lámpara", "window" to "Ventana", "curtain" to "Cortina", "door" to "Puerta",
        "room" to "Habitación", "interior design" to "Decoración", "kitchen" to "Cocina",
        "sink" to "Lavabo", "bathtub" to "Tina", "pillow" to "Almohada", "cushion" to "Cojín",
        "blanket" to "Cobija", "carpet" to "Alfombra", "rug" to "Alfombra", "wall" to "Pared",
        "ceiling" to "Techo", "stairs" to "Escaleras", "mirror" to "Espejo", "clock" to "Reloj",
        "vase" to "Florero", "candle" to "Vela", "fireplace" to "Chimenea", "houseplant" to "Planta de interior",
        // Objetos y tecnología
        "television" to "Televisor", "computer" to "Computadora", "laptop" to "Laptop",
        "mobile phone" to "Celular", "screen" to "Pantalla", "monitor" to "Monitor",
        "keyboard" to "Teclado", "camera" to "Cámara", "headphones" to "Audífonos",
        "musical instrument" to "Instrumento musical", "guitar" to "Guitarra", "piano" to "Piano",
        "book" to "Libro", "paper" to "Papel", "pen" to "Bolígrafo", "bag" to "Bolso",
        "backpack" to "Mochila", "umbrella" to "Paraguas", "toy" to "Juguete", "balloon" to "Globo",
        "glasses" to "Lentes", "sunglasses" to "Gafas de sol", "bottle" to "Botella", "cup" to "Taza",
        "mug" to "Taza", "plate" to "Plato", "tableware" to "Vajilla", "cutlery" to "Cubiertos",
        "wheel" to "Rueda", "tire" to "Llanta", "poster" to "Afiche", "painting" to "Cuadro",
        "art" to "Arte", "sculpture" to "Escultura", "statue" to "Estatua", "flag" to "Bandera",
        // Ropa y personas
        "jacket" to "Chaqueta", "shoe" to "Zapato", "jeans" to "Jeans", "hat" to "Sombrero",
        "cap" to "Gorra", "scarf" to "Bufanda", "hand" to "Mano", "smile" to "Sonrisa",
        "selfie" to "Selfi", "beard" to "Barba", "hair" to "Cabello", "eyelash" to "Pestañas",
        "skin" to "Piel", "sitting" to "Sentado", "standing" to "De pie", "crowd" to "Multitud",
        "team" to "Equipo",
        // Comida
        "food" to "Comida", "fruit" to "Fruta", "vegetable" to "Verdura", "bread" to "Pan",
        "pizza" to "Pizza", "cake" to "Pastel", "cookie" to "Galleta", "coffee" to "Café",
        "juice" to "Jugo", "drink" to "Bebida", "dessert" to "Postre", "rice" to "Arroz",
        // Naturaleza y exterior
        "plant" to "Planta", "flower" to "Flor", "tree" to "Árbol", "grass" to "Césped",
        "leaf" to "Hoja", "sky" to "Cielo", "cloud" to "Nube", "sun" to "Sol",
        "mountain" to "Montaña", "lake" to "Lago", "river" to "Río", "sea" to "Mar",
        "beach" to "Playa", "sand" to "Arena", "rock" to "Roca", "garden" to "Jardín",
        "park" to "Parque", "forest" to "Bosque", "snow" to "Nieve", "volcano" to "Volcán",
        "building" to "Edificio", "house" to "Casa", "skyscraper" to "Rascacielos",
        "road" to "Calle", "bridge" to "Puente", "fence" to "Cerca", "city" to "Ciudad",
        // Animales y vehículos
        "dog" to "Perro", "cat" to "Gato", "bird" to "Pájaro", "fish" to "Pez", "horse" to "Caballo",
        "pet" to "Mascota", "insect" to "Insecto", "butterfly" to "Mariposa",
        "car" to "Auto", "bus" to "Bus", "bicycle" to "Bicicleta", "motorcycle" to "Moto",
        "vehicle" to "Vehículo", "boat" to "Bote", "airplane" to "Avión", "train" to "Tren",
        // Colores y materiales frecuentes
        "wood" to "Madera", "metal" to "Metal", "glass" to "Vidrio", "porcelain" to "Porcelana",
        "textile" to "Tela", "light" to "Luz", "darkness" to "Oscuridad",
        // Formas y escenas que el modelo suele devolver en fotos de pantallas o dibujos
        "pattern" to "Patrón", "screenshot" to "Captura de pantalla", "monochrome" to "Blanco y negro",
        "event" to "Evento", "fun" to "Diversión", "leisure" to "Ocio", "musical" to "Música",
        "christmas" to "Navidad", "net" to "Red", "nail" to "Uña", "tattoo" to "Tatuaje"
    )
}

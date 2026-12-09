package tr.canugur.phone

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

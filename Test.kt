import java.io.File
import java.util.regex.Pattern

fun main() {
    val jsonString = File("x2response.json").readText()
    val pattern = Pattern.compile("data-fquality=\"([^\"]+)\"")
    val matcher = pattern.matcher(jsonString)
    val qualities = mutableSetOf<String>()
    while(matcher.find()) {
        qualities.add(matcher.group(1))
    }
    println(qualities.joinToString(", "))
}

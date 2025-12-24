import java.io.File

data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val year: Int,
    val genre: String,
    val isRead: Boolean = false,
    val rating: Int? = null, // 1-5
    val location: String = ""
)

data class ReadingStat(
    val totalBooks: Int,
    val readBooks: Int,
    val favoriteGenre: String
)

class LibraryManager {
    private val books = mutableListOf<Book>()
    private val file = File("library.txt")
    private var nextId = 1

    init { loadBooks() }

    // Добавление книги
    fun addBook(title: String, author: String, year: Int, genre: String, location: String = "") {
        books.add(Book(nextId++, title, author, year, genre, false, null, location))
        saveBooks()
        println("Книга добавлена!")
    }

    // Редактирование книги
    fun editBook(id: Int, title: String, author: String, year: Int, genre: String, location: String) {
        books.find { it.id == id }?.let {
            books[books.indexOf(it)] = it.copy(title = title, author = author, year = year, genre = genre, location = location)
            saveBooks()
            println("Книга обновлена!")
        } ?: println("Книга не найдена")
    }

    // Отметка как прочитанной с оценкой
    fun markAsRead(id: Int, rating: Int? = null) {
        books.find { it.id == id }?.let {
            val validRating = rating?.coerceIn(1, 5)
            books[books.indexOf(it)] = it.copy(isRead = true, rating = validRating)
            saveBooks()
            println("Книга отмечена как прочитанная${if (validRating != null) " с оценкой $validRating" else ""}!")
        } ?: println("Книга не найдена")
    }

    // Показать все книги
    fun showAllBooks() {
        if (books.isEmpty()) {
            println("Библиотека пуста")
            return
        }
        books.forEach(::printBook)
    }

    // Поиск книг
    fun searchBooks(title: String? = null, author: String? = null, genre: String? = null, year: Int? = null) {
        val results = books.filter {
            (title == null || it.title.contains(title, true)) &&
                    (author == null || it.author.contains(author, true)) &&
                    (genre == null || it.genre.contains(genre, true)) &&
                    (year == null || it.year == year)
        }
        if (results.isEmpty()) println("Книги не найдены") else results.forEach(::printBook)
    }

    // Фильтрация
    fun filterBooks(isRead: Boolean? = null, minRating: Int? = null) {
        val results = books.filter {
            (isRead == null || it.isRead == isRead) &&
                    (minRating == null || (it.rating ?: 0) >= minRating)
        }
        if (results.isEmpty()) println("Книги не найдены") else results.forEach(::printBook)
    }

    // Статистика
    fun showStatistics() {
        val total = books.size
        val read = books.count { it.isRead }
        val favoriteGenre = books.groupBy { it.genre }.maxByOrNull { it.value.size }?.key ?: "Нет данных"

        println("=== СТАТИСТИКА ===")
        println("Всего книг: $total")
        println("Прочитано: $read (${if (total > 0) (read * 100 / total) else 0}%)")
        println("Любимый жанр: $favoriteGenre")

        val avgRating = books.filter { it.rating != null }.mapNotNull { it.rating }.average()
        if (!avgRating.isNaN()) println("Средний рейтинг: ${"%.1f".format(avgRating)}")

        println("\nПо жанрам:")
        books.groupBy { it.genre }.forEach { (genre, genreBooks) ->
            val readInGenre = genreBooks.count { it.isRead }
            println("  $genre: ${genreBooks.size} книг ($readInGenre прочитано)")
        }
    }

    // Рекомендации
    fun getRecommendations() {
        val unreadBooks = books.filter { !it.isRead }
        if (unreadBooks.isEmpty()) {
            println("Все книги прочитаны!")
            return
        }

        val favoriteGenre = books.filter { it.isRead && it.rating != null }
            .groupBy { it.genre }
            .maxByOrNull { it.value.sumOf { book -> book.rating ?: 0 } }?.key

        val recommendations = if (favoriteGenre != null) {
            unreadBooks.filter { it.genre == favoriteGenre }
        } else {
            unreadBooks
        }

        println("=== РЕКОМЕНДАЦИИ ===")
        if (recommendations.isEmpty()) {
            println("Нет рекомендаций")
        } else {
            recommendations.take(5).forEach(::printBook)
        }
    }

    // Сохранение/загрузка
    private fun saveBooks() {
        file.writeText(books.joinToString("\n") {
            "${it.id}|${it.title}|${it.author}|${it.year}|${it.genre}|${it.isRead}|${it.rating ?: ""}|${it.location}"
        })
    }

    private fun loadBooks() {
        if (file.exists()) {
            file.readLines().forEach { line ->
                val parts = line.split("|")
                if (parts.size == 8) {
                    val book = Book(
                        id = parts[0].toInt(),
                        title = parts[1],
                        author = parts[2],
                        year = parts[3].toInt(),
                        genre = parts[4],
                        isRead = parts[5].toBoolean(),
                        rating = parts[6].takeIf { it.isNotBlank() }?.toInt(),
                        location = parts[7]
                    )
                    books.add(book)
                    if (book.id >= nextId) nextId = book.id + 1
                }
            }
        }
    }

    private fun printBook(book: Book) {
        val status = if (book.isRead) "✓" else " "
        val rating = book.rating?.let { " ★$it" } ?: ""
        println("${book.id}. [$status] ${book.title} - ${book.author} (${
            book.year}) [${book.genre}]$rating - ${book.location}")
    }
}

fun main() {
    val lm = LibraryManager()
    val scanner = java.util.Scanner(System.`in`)

    while (true) {
        println("""
            === ДОМАШНЯЯ БИБЛИОТЕКА ===
            1. Все книги
            2. Добавить книгу
            3. Найти книгу
            4. Отметить как прочитанную
            5. Статистика
            6. Рекомендации
            7. Фильтр по статусу/рейтингу
            0. Выход
        """.trimIndent())

        when (scanner.nextLine()) {
            "1" -> lm.showAllBooks()
            "2" -> {
                print("Название: "); val title = scanner.nextLine()
                print("Автор: "); val author = scanner.nextLine()
                print("Год: "); val year = scanner.nextLine().toIntOrNull() ?: 0
                print("Жанр: "); val genre = scanner.nextLine()
                print("Местоположение: "); val location = scanner.nextLine()
                lm.addBook(title, author, year, genre, location)
            }
            "3" -> {
                print("Название: "); val t = scanner.nextLine().takeIf { it.isNotBlank() }
                print("Автор: "); val a = scanner.nextLine().takeIf { it.isNotBlank() }
                print("Жанр: "); val g = scanner.nextLine().takeIf { it.isNotBlank() }
                print("Год: "); val y = scanner.nextLine().takeIf { it.isNotBlank() }?.toIntOrNull()
                lm.searchBooks(t, a, g, y)
            }
            "4" -> {
                print("ID книги: "); val id = scanner.nextLine().toIntOrNull() ?: 0
                print("Оценка (1-5, Enter - без оценки): ");
                val rating = scanner.nextLine().takeIf { it.isNotBlank() }?.toIntOrNull()
                lm.markAsRead(id, rating)
            }
            "5" -> lm.showStatistics()
            "6" -> lm.getRecommendations()
            "7" -> {
                println("Фильтр по: 1 - прочитанные, 2 - непрочитанные, 3 - рейтинг")
                when (scanner.nextLine()) {
                    "1" -> lm.filterBooks(isRead = true)
                    "2" -> lm.filterBooks(isRead = false)
                    "3" -> {
                        print("Минимальный рейтинг (1-5): ");
                        val minRating = scanner.nextLine().toIntOrNull()?.coerceIn(1, 5)
                        lm.filterBooks(minRating = minRating)
                    }
                }
            }
            "0" -> return
        }
        println()
    }
}
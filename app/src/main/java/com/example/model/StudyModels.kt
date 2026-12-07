package com.example.model

enum class StudySection(val id: String, val label: String) {
  CHRONOLOGY("chronology", "Хронология"),
  HISTORIOGRAPHY("historiography", "Историография"),
  DICTIONARY("dictionary", "Словарь"),
  ENUMERATIONS("enumerations", "Перечисления"),
}

enum class EraFilter(val id: String, val label: String, val shortLabel: String) {
  ALL("all", "Все периоды", "Все"),
  AEGEAN("aegean", "Эгейский (Крито-микенский)", "Эгейский"),
  HOMERIC("homeric", "Гомеровский («Тёмные века»)", "Гомеровский"),
  ARCHAIC("archaic", "Архаический период", "Архаика"),
  CLASSICAL("classical", "Классический период", "Классика"),
  HELLENISTIC("hellenistic", "Эллинистический период", "Эллинизм"),
}

data class HistoricalPeriod(
  val id: String,
  val era: EraFilter,
  val number: Int,
  val title: String,
  val dateRange: String,
  val details: String,
)

data class ChronologyEvent(
  val id: String,
  val era: EraFilter,
  val subGroup: String,
  val dateDisplay: String,
  val sortYearBce: Int, // Higher = earlier (e.g. 2000 BCE before 490 BCE)
  val title: String,
  val details: String,
)

data class HistoriographyConcept(
  val id: String,
  val term: String,
  val explanation: String,
)

data class DictionaryTerm(
  val id: String,
  val term: String,
  val definition: String,
) {
  val firstLetter: Char
    get() = term.first().uppercaseChar()
}

data class EnumerationGroup(
  val heading: String,
  val items: List<String>,
)

data class EnumerationTopic(
  val id: String,
  val title: String,
  val subtitle: String,
  val groups: List<EnumerationGroup>,
)

data class FlashcardItem(
  val id: String,
  val section: StudySection,
  val categoryLabel: String,
  val frontTitle: String,
  val frontHint: String,
  val backAnswer: String,
)

data class QuizQuestion(
  val id: String,
  val itemId: String,
  val section: StudySection,
  val categoryLabel: String,
  val prompt: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String,
)

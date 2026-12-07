package com.example.data

import com.example.model.ChronologyEvent
import com.example.model.FlashcardItem
import com.example.model.QuizQuestion
import com.example.model.StudySection
import kotlin.random.Random

object CurriculumQuizGenerator {

  val allFlashcards: List<FlashcardItem> by lazy {
    val chronoCards = ChronologyData.events.map { ev ->
      FlashcardItem(
        id = ev.id,
        section = StudySection.CHRONOLOGY,
        categoryLabel = ev.subGroup,
        frontTitle = ev.dateDisplay,
        frontHint = "Какое событие относится к этой дате?",
        backAnswer = "${ev.title}\n\n${ev.details}",
      )
    }
    val histCards = TopicsAndHistoriographyData.historiographyConcepts.map { c ->
      FlashcardItem(
        id = c.id,
        section = StudySection.HISTORIOGRAPHY,
        categoryLabel = "Почему так называется?",
        frontTitle = c.term,
        frontHint = "Объясните происхождение и смысл понятия",
        backAnswer = c.explanation,
      )
    }
    val dictCards = DictionaryData.terms.map { t ->
      FlashcardItem(
        id = t.id,
        section = StudySection.DICTIONARY,
        categoryLabel = "Словарь понятий",
        frontTitle = t.term,
        frontHint = "Что такое? / Кто такой?",
        backAnswer = t.definition,
      )
    }
    val enumCards = TopicsAndHistoriographyData.enumerationTopics.map { topic ->
      val summary = topic.groups.joinToString("\n\n") { grp ->
        "${grp.heading}:\n• ${grp.items.joinToString("\n• ")}"
      }
      FlashcardItem(
        id = topic.id,
        section = StudySection.ENUMERATIONS,
        categoryLabel = "Перечислите",
        frontTitle = topic.title,
        frontHint = topic.subtitle,
        backAnswer = summary,
      )
    }
    chronoCards + histCards + dictCards + enumCards
  }

  fun flashcardsFor(
    sectionFilter: StudySection?,
    onlyBookmarks: Boolean,
    onlyUnmastered: Boolean,
    bookmarkedIds: Set<String>,
    masteredIds: Set<String>,
  ): List<FlashcardItem> {
    return allFlashcards.filter { card ->
      val matchesSection = sectionFilter == null || card.section == sectionFilter
      val matchesBookmark = !onlyBookmarks || bookmarkedIds.contains(card.id)
      val matchesMastered = !onlyUnmastered || !masteredIds.contains(card.id)
      matchesSection && matchesBookmark && matchesMastered
    }
  }

  fun generateQuiz(
    sectionFilter: StudySection?,
    questionCount: Int = 10,
    seed: Int = Random.nextInt(),
  ): List<QuizQuestion> {
    val rng = Random(seed)
    val pool = mutableListOf<QuizQuestion>()

    if (sectionFilter == null || sectionFilter == StudySection.CHRONOLOGY) {
      val events = ChronologyData.events
      events.forEach { ev ->
        val distractors = events
          .filter { it.id != ev.id && it.dateDisplay != ev.dateDisplay }
          .shuffled(rng)
          .take(3)
        if (distractors.size == 3) {
          val askDate = rng.nextBoolean()
          if (askDate) {
            val rawOptions = (listOf(ev.dateDisplay) + distractors.map { it.dateDisplay }).shuffled(rng)
            pool += QuizQuestion(
              id = "q_date_${ev.id}",
              itemId = ev.id,
              section = StudySection.CHRONOLOGY,
              categoryLabel = "Датировка",
              prompt = "Когда произошло событие: «${ev.title}»?",
              options = rawOptions,
              correctIndex = rawOptions.indexOf(ev.dateDisplay),
              explanation = "${ev.dateDisplay} — ${ev.title}. ${ev.details}",
            )
          } else {
            val rawOptions = (listOf(ev.title) + distractors.map { it.title }).shuffled(rng)
            pool += QuizQuestion(
              id = "q_ev_${ev.id}",
              itemId = ev.id,
              section = StudySection.CHRONOLOGY,
              categoryLabel = "Событие по дате",
              prompt = "Какое событие относится к дате: ${ev.dateDisplay}?",
              options = rawOptions,
              correctIndex = rawOptions.indexOf(ev.title),
              explanation = "${ev.dateDisplay} — ${ev.title}. ${ev.details}",
            )
          }
        }
      }
    }

    if (sectionFilter == null || sectionFilter == StudySection.HISTORIOGRAPHY) {
      val concepts = TopicsAndHistoriographyData.historiographyConcepts
      concepts.forEach { c ->
        val distractors = concepts.filter { it.id != c.id }.shuffled(rng).take(3)
        val rawOptions = (listOf(c.term) + distractors.map { it.term }).shuffled(rng)
        pool += QuizQuestion(
          id = "q_hist_${c.id}",
          itemId = c.id,
          section = StudySection.HISTORIOGRAPHY,
          categoryLabel = "Историография",
          prompt = "О каком понятии идёт речь?\n«${c.explanation}»",
          options = rawOptions,
          correctIndex = rawOptions.indexOf(c.term),
          explanation = "${c.term}: ${c.explanation}",
        )
      }
    }

    if (sectionFilter == null || sectionFilter == StudySection.DICTIONARY) {
      val terms = DictionaryData.terms
      terms.forEach { t ->
        val distractors = terms.filter { it.id != t.id }.shuffled(rng).take(3)
        if (rng.nextBoolean()) {
          val rawOptions = (listOf(t.term) + distractors.map { it.term }).shuffled(rng)
          pool += QuizQuestion(
            id = "q_dict_t_${t.id}",
            itemId = t.id,
            section = StudySection.DICTIONARY,
            categoryLabel = "Словарь",
            prompt = "Какой термин соответствует определению?\n«${t.definition}»",
            options = rawOptions,
            correctIndex = rawOptions.indexOf(t.term),
            explanation = "${t.term} — ${t.definition}",
          )
        } else {
          val rawOptions = (listOf(t.definition) + distractors.map { it.definition }).shuffled(rng)
          pool += QuizQuestion(
            id = "q_dict_d_${t.id}",
            itemId = t.id,
            section = StudySection.DICTIONARY,
            categoryLabel = "Словарь",
            prompt = "Что означает понятие «${t.term}»?",
            options = rawOptions,
            correctIndex = rawOptions.indexOf(t.definition),
            explanation = "${t.term} — ${t.definition}",
          )
        }
      }
    }

    if (sectionFilter == null || sectionFilter == StudySection.ENUMERATIONS) {
      pool += buildEnumerationQuizQuestions(rng)
    }

    return pool.shuffled(rng).take(questionCount.coerceAtMost(pool.size))
  }

  private fun buildEnumerationQuizQuestions(rng: Random): List<QuizQuestion> {
    val staticItems = listOf(
      Triple(
        "enum_tribes",
        "Кто НЕ входит в четыре основных греческих племени, а считается догреческим населением?",
        "Пеласги" to listOf("Ахейцы", "Ионийцы", "Дорийцы"),
      ),
      Triple(
        "enum_archons",
        "Сколько архонтов-фесмофетов входило в коллегию девяти афинских архонтов?",
        "6 (шесть)" to listOf("1 (один)", "3 (три)", "9 (девять)"),
      ),
      Triple(
        "enum_archons",
        "Кто из афинских архонтов ведал религиозными культами, делами о святотатстве и убийствах?",
        "Архонт-басилей" to listOf("Архонт-эпоним", "Архонт-полемарх", "Грамматевс"),
      ),
      Triple(
        "enum_lawgivers",
        "Кто из перечисленных законодателей архаической поры действовал в Локрах (Южная Италия)?",
        "Залевк" to listOf("Харонд", "Драконт", "Солон"),
      ),
      Triple(
        "enum_tyrants",
        "Кто относился к «старшим тиранам» (VII–VI вв. до н. э.) в Коринфе?",
        "Кипсел и Периандр" to listOf("Дионисий Старший и Агафокл", "Ясон Ферский и Ликофрон", "Орфагор и Клисфен"),
      ),
      Triple(
        "enum_poets",
        "Кто из архаических поэтов прославился в жанре ямбов?",
        "Архилох" to listOf("Гомер", "Сапфо", "Тиртей"),
      ),
      Triple(
        "enum_historians",
        "Кто из перечисленных авторов относится к ранним прозаическим историкам — логографам?",
        "Гекатей Милетский" to listOf("Фукидид", "Полибий", "Плутарх"),
      ),
      Triple(
        "enum_dramatists",
        "Кто из греческих комедиографов представляет новую аттическую комедию?",
        "Менандр" to listOf("Аристофан", "Кратин", "Евполид"),
      ),
      Triple(
        "enum_greco_persian_leaders",
        "Кто командовал греками в битве при Платеях (479 г. до н. э.) со стороны Спарты?",
        "Павсаний" to listOf("Мильтиад", "Фемистокл", "Аристид"),
      ),
      Triple(
        "enum_peloponnesian_leaders",
        "Кто из перечисленных деятелей был сиракузским полководцем в эпоху Пелопоннесской войны?",
        "Гермократ" to listOf("Брасид", "Алкивиад", "Тиссаферн"),
      ),
    )

    return staticItems.mapIndexed { idx, (itemId, prompt, pair) ->
      val correct = pair.first
      val options = (listOf(correct) + pair.second).shuffled(rng)
      QuizQuestion(
        id = "q_enum_$idx",
        itemId = itemId,
        section = StudySection.ENUMERATIONS,
        categoryLabel = "Перечисления",
        prompt = prompt,
        options = options,
        correctIndex = options.indexOf(correct),
        explanation = "Верный ответ: $correct.",
      )
    }
  }

  fun generateTimelineRound(seed: Int = Random.nextInt()): List<ChronologyEvent> {
    val rng = Random(seed)
    val distinctByYear = ChronologyData.events
      .distinctBy { it.sortYearBce }
      .shuffled(rng)
      .take(4)
    return distinctByYear
  }
}

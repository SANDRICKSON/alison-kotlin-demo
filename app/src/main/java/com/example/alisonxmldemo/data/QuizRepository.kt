package com.example.alisonxmldemo.data

import com.example.alisonxmldemo.R
import com.example.alisonxmldemo.model.Question

object QuizRepository {

    fun getQuestions(): List<Question> {
        return listOf(
            Question(
                id = 1,
                questionText = "რომელი ცხოველია სურათზე?",
                imageResId = R.drawable.lion,
                options = listOf("ვეფხვი", "ლომი", "მგელი", "დათვი"),
                correctOptionIndex = 1
            ),
            Question(
                id = 2,
                questionText = "რომელი ცხოველია სურათზე?",
                imageResId = R.drawable.elephant,
                options = listOf("ჟირაფი", "სპილო", "დელფინი", "მელა"),
                correctOptionIndex = 1
            ),
            Question(
                id = 3,
                questionText = "რომელი ცხოველია სურათზე?",
                imageResId = R.drawable.dolphin,
                options = listOf("დელფინი", "ვეფხვი", "ბოცვერი", "დათვი"),
                correctOptionIndex = 0
            ),
            Question(
                id = 4,
                questionText = "რომელი ცხოველია სურათზე?",
                imageResId = R.drawable.fox,
                options = listOf("მგელი", "ბოცვერი", "მელა", "ჟირაფი"),
                correctOptionIndex = 2
            ),
            Question(
                id = 5,
                questionText = "რომელი ცხოველია სურათზე?",
                imageResId = R.drawable.giraffe,
                options = listOf("სპილო", "ჟირაფი", "ლომი", "მგელი"),
                correctOptionIndex = 1
            ),
            Question(
                id = 6,
                questionText = "რომელი ცხოველია სურათზე?",
                imageResId = R.drawable.tiger,
                options = listOf("ვეფხვი", "ლომი", "დათვი", "მელა"),
                correctOptionIndex = 0
            ),
            Question(
                id = 7,
                questionText = "რომელი ცხოველია სურათზე?",
                imageResId = R.drawable.wolf,
                options = listOf("ბოცვერი", "მგელი", "დელფინი", "სპილო"),
                correctOptionIndex = 1
            ),
            Question(
                id = 8,
                questionText = "რომელი ცხოველია სურათზე?",
                imageResId = R.drawable.bear,
                options = listOf("დათვი", "ლომი", "ჟირაფი", "მელა"),
                correctOptionIndex = 0
            ),
            Question(
                id = 9,
                questionText = "რომელი ცხოველია სურათზე?",
                imageResId = R.drawable.rabbit,
                options = listOf("მგელი", "ვეფხვი", "ბოცვერი", "სპილო"),
                correctOptionIndex = 2
            ),
            Question(
                id = 10,
                questionText = "რომელია დედამიწის ყველაზე უდიდესი ხმელეთის ცხოველი?",
                imageResId = null,
                options = listOf("აფრიკული სპილო", "ჟირაფი", "თეთრი დათვი", "ლომი"),
                correctOptionIndex = 0
            )
        )
    }
}

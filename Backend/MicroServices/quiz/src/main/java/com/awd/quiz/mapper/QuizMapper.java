package com.awd.quiz.mapper;

import com.awd.quiz.dto.QuestionRequest;
import com.awd.quiz.dto.QuestionResponse;
import com.awd.quiz.dto.QuizRequest;
import com.awd.quiz.dto.QuizResponse;
import com.awd.quiz.entity.Question;
import com.awd.quiz.entity.Quiz;

import java.util.List;
import java.util.stream.Collectors;

/** Converts between entities and DTOs. */
public final class QuizMapper {

    private QuizMapper() {
    }

    public static Question toEntity(QuestionRequest request, Quiz quiz) {
        return new Question(request.text(), request.explanation(), quiz);
    }

    public static QuestionResponse toResponse(Question question) {
        if (question == null) return null;
        return new QuestionResponse(question.getId(), question.getText(), question.getExplanation());
    }

    public static Quiz toEntity(QuizRequest request) {
        Quiz quiz = new Quiz(
                request.title(),
                request.topic(),
                request.difficulty(),
                request.pointsAwarded() != null ? request.pointsAwarded() : 20
        );
        if (request.active() != null) quiz.setActive(request.active());

        if (request.questions() != null) {
            for (QuestionRequest qr : request.questions()) {
                quiz.getQuestions().add(toEntity(qr, quiz));
            }
        }
        return quiz;
    }

    public static QuizResponse toResponse(Quiz quiz) {
        List<QuestionResponse> questions = quiz.getQuestions().stream()
                .map(QuizMapper::toResponse)
                .collect(Collectors.toList());
        return new QuizResponse(
                quiz.getId(),
                quiz.getTitle(),
                quiz.getTopic(),
                quiz.getDifficulty(),
                quiz.getPointsAwarded(),
                quiz.getActive(),
                questions
        );
    }

    public static void updateEntity(Quiz quiz, QuizRequest request) {
        quiz.setTitle(request.title());
        if (request.topic() != null) quiz.setTopic(request.topic());
        if (request.difficulty() != null) quiz.setDifficulty(request.difficulty());
        if (request.pointsAwarded() != null) quiz.setPointsAwarded(request.pointsAwarded());
        if (request.active() != null) quiz.setActive(request.active());
    }
}

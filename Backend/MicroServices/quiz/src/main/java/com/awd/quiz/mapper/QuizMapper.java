package com.awd.quiz.mapper;

import com.awd.quiz.dto.*;
import com.awd.quiz.entity.AnswerOption;
import com.awd.quiz.entity.Question;
import com.awd.quiz.entity.Quiz;
import com.awd.quiz.entity.QuizAttempt;

import java.util.List;
import java.util.stream.Collectors;

/** Converts between entities and DTOs. */
public final class QuizMapper {

    private QuizMapper() {
    }

    public static AnswerOption toEntity(AnswerOptionRequest request, Question question) {
        return new AnswerOption(request.text(), Boolean.TRUE.equals(request.correct()), question);
    }

    public static AnswerOptionResponse toResponse(AnswerOption option) {
        if (option == null) return null;
        return new AnswerOptionResponse(option.getId(), option.getText(), option.isCorrect());
    }

    public static Question toEntity(QuestionRequest request, Quiz quiz) {
        Question question = new Question(request.text(), request.explanation(), quiz);
        if (request.options() != null) {
            for (AnswerOptionRequest optReq : request.options()) {
                question.getOptions().add(toEntity(optReq, question));
            }
        }
        return question;
    }

    public static QuestionResponse toResponse(Question question) {
        if (question == null) return null;
        List<AnswerOptionResponse> options = question.getOptions().stream()
                .map(QuizMapper::toResponse)
                .collect(Collectors.toList());
        return new QuestionResponse(question.getId(), question.getText(), question.getExplanation(), options);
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

    public static QuizSubmitResponse toSubmitResponse(QuizAttempt attempt) {
        return new QuizSubmitResponse(
                attempt.getId(),
                attempt.getQuizId(),
                attempt.getPupilId(),
                attempt.getClassId(),
                attempt.getScore(),
                attempt.getTotal(),
                attempt.isPassed(),
                attempt.getPointsAwarded()
        );
    }

    public static QuizAttemptResponse toAttemptResponse(QuizAttempt attempt) {
        return new QuizAttemptResponse(
                attempt.getId(),
                attempt.getQuizId(),
                attempt.getPupilId(),
                attempt.getClassId(),
                attempt.getScore(),
                attempt.getTotal(),
                attempt.isPassed(),
                attempt.getPointsAwarded(),
                attempt.getSubmittedAt()
        );
    }
}

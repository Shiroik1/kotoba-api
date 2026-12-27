package com.tofudev.kotoba_api.dto.request;

import java.util.List;

public record QuizSubmissionRequest(
    List<QuizAnswerRequest> answers
) {

}

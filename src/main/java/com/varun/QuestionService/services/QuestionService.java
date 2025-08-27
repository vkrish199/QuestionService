package com.varun.QuestionService.services;

import com.varun.QuestionService.daos.QuestionDao;
import com.varun.QuestionService.models.Question;
import com.varun.QuestionService.models.QuestionWrapper;
import com.varun.QuestionService.models.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuestionService {

    @Autowired
    private QuestionDao questionDao;

    public ResponseEntity<List<Question>> getAllQuestions() {
        try {
            return new ResponseEntity<>(questionDao.findAll(), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
        }
    }

    public ResponseEntity<List<Question>> getQuestionsByCategory(String category) {

        try {
            return new ResponseEntity<>(questionDao.findByCategory(category), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
        }

    }

    public ResponseEntity<String> addQuestions(List<Question> questions) {

        try {
            questionDao.saveAll(questions);
            return new ResponseEntity<>("Questions added successfully", HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed", HttpStatus.BAD_REQUEST);
        }

    }

    public ResponseEntity<List<Integer>> getQuestionsForQuiz(String category, int numQ) {
        List<Integer> questions = questionDao
                .findRandomQuestionsBYCategory(category,
                        numQ);
        return new ResponseEntity<>(questions, HttpStatus.OK);
    }

    public ResponseEntity<List<QuestionWrapper>> getQuestionsFromId(List<Integer> questionIds) {
        List<QuestionWrapper> wrappers = new ArrayList<>();

        List<Question> questions = new ArrayList<>();

        for(Integer id : questionIds) {
            questions.add(questionDao.findById(id).get());
        }

        for(Question q : questions) {
            QuestionWrapper wrapper = new QuestionWrapper(q.getQid(),
                    q.getQuestionTitle(),
                    q.getOption1(),
                    q.getOption2(),
                    q.getOption3(),
                    q.getOption4());
            wrappers.add(wrapper);
        }

        return new ResponseEntity<>(wrappers, HttpStatus.OK);

    }

    public ResponseEntity<String> getScore(List<Response> responses) {
        try {
            int result = 0;
            for(Response response : responses) {
                Question question = questionDao.findById(response.getId()).get();
                if(response.getResponse().equals(question.getRightAnswer())) {
                    result++;
                }
            }
            return new ResponseEntity<>("Score: " + result + " out of " + responses.size(),
                    HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Unable to calculate score", HttpStatus.BAD_REQUEST);
        }
    }
}
